package net.notaglitch.solarsim.api.asset;

import static org.junit.Assert.*;

import java.nio.charset.StandardCharsets;
import org.junit.Test;

public class AssetTest {
    static byte[] png(int w, int h) {
        byte[] a = new byte[40];
        byte[] head = {(byte) 137, 'P', 'N', 'G', 13, 10, 26, 10, 0, 0, 0, 13, 'I', 'H', 'D', 'R'};
        System.arraycopy(head, 0, a, 0, 16);
        for (int i = 0; i < 4; i++) { a[16 + i] = (byte) (w >>> 24 - 8 * i); a[20 + i] = (byte) (h >>> 24 - 8 * i); }
        return a;
    }

    static byte[] ogg(int channels, int rate, String codec) {
        byte[] a = new byte[80];
        a[0] = 'O'; a[1] = 'g'; a[2] = 'g'; a[3] = 'S'; a[26] = 1; a[27] = 30; a[28] = 1;
        for (int i = 0; i < 6; i++) a[29 + i] = (byte) codec.charAt(i);
        a[39] = (byte) channels;
        for (int i = 0; i < 4; i++) a[40 + i] = (byte) (rate >>> 8 * i);
        return a;
    }

    @Test public void checksFormatsAndSizes() {
        assertNull(AssetRules.problem("a.png", png(64, 64)));
        assertTrue(AssetRules.problem("a.png", png(4096, 64)).contains("4096"));
        assertTrue(AssetRules.problem("a.png", new byte[64]).contains("PNG"));
        assertNull(AssetRules.problem("a.ogg", ogg(2, 44100, "vorbis")));
        assertTrue(AssetRules.problem("a.ogg", ogg(6, 44100, "vorbis")).contains("stereo"));
        assertTrue(AssetRules.problem("a.ogg", ogg(2, 44100, "opusop")).contains("Vorbis"));
        assertNotNull(AssetRules.problem("a.wav", new byte[9]));
        assertNotNull(AssetRules.problem("a.ttf", new byte[64]));
        assertNull(AssetRules.problem("readme.txt", new byte[3]));
    }

    @Test public void readsModels() {
        ModelData m = ModelData.parse("# box\nv 0 0 0\nv 10 0 0\nv 10 4 0\nv 0 4 3\nvt 0 0\nvt 1 0\nvt 1 1\nusemtl hull\nf 1/1 2/2 3/3 4/1\nusemtl glass\nf -4 -3 -2\n");
        assertEquals(3, m.triangles());
        assertEquals("hull", m.material(1));
        assertEquals("glass", m.material(2));
        assertTrue(m.textured(0));
        assertFalse(m.textured(2));
        assertEquals(10f, m.position(0, 1, 0), 0);
        for (String bad : new String[]{"", "v 0 0 0\nf 1 2 3", "v a b c", "v 0 0\n", "v 1e30 0 0"})
            assertThrows(bad, IllegalArgumentException.class, () -> ModelData.parse(bad));
        assertNotNull(AssetRules.problem("x.obj", "f 1 2 3".getBytes(StandardCharsets.UTF_8)));
    }

    @Test public void readsVisuals() {
        var all = VisualDef.parse("""
            {"visuals":[
              {"type":"ship","target":"frigate","layers":[{"polygon":[10,0,-8,5,-8,-5],"fill":"#FF8899AA"},{"sprite":"ships/f.png","columns":4,"rows":2,"frames":7,"movingOnly":true},{"model":"ships/f.obj","materials":{"hull":"#FF112233"}}]},
              {"type":"icon","target":"solarsim:ore","image":"assets/ore.png"},
              {"type":"music","target":"solarsim:music/galaxy","loop":"m.ogg"},
              {"type":"effect","id":"boom","count":50}]}""", "mymod");
        assertEquals(4, all.size());
        assertEquals("mymod:frigate", all.get(0).target().toString());
        assertEquals(7, all.get(0).layers().get(1).frames());
        assertEquals(Integer.valueOf(0xFF112233), all.get(0).layers().get(2).materials().get("hull"));
        assertEquals(java.util.List.of("ships/f.png", "ships/f.obj"), all.get(0).files());
        assertEquals("ore.png", all.get(1).file());
        assertEquals(50, all.get(3).particles().count());
        for (String bad : new String[]{"{\"type\":\"x\",\"target\":\"a\"}", "{\"type\":\"icon\",\"target\":\"other:a\",\"image\":\"a.png\"}",
                "{\"type\":\"icon\",\"target\":\"a\",\"image\":\"../a.png\"}", "{\"type\":\"icon\",\"target\":\"a\",\"image\":\"a.jpg\"}",
                "{\"type\":\"ship\",\"target\":\"a\",\"layers\":[]}", "{\"type\":\"ship\",\"target\":\"a\",\"layers\":[{\"polygon\":[1,2,3]}]}",
                "{\"type\":\"effect\",\"id\":\"a\",\"count\":9999}", "{\"type\":\"effect\",\"id\":\"solarsim:a\"}"})
            assertThrows(bad, IllegalArgumentException.class, () -> VisualDef.parse(bad, "mymod"));
    }

    @Test public void readsIconsMadeOfShapes() {
        VisualDef v = VisualDef.parse("""
            {"type":"icon","target":"power","shapes":[{"disc":[0,0,0.98],"color":"#0D1029"},{"ring":[0,0,0.6],"width":0.1,"from":180,"to":270,"color":"#7562C6"},
             {"curve":[-0.5,0,0.5,0.25]},{"polygon":[0,-1,1,1,-1,1],"color":"#80FF0000"},{"glow":[0.1,0.2,0.3],"power":1}]}""", "mymod").get(0);
        assertEquals(5, v.shapes().size());
        assertTrue(v.files().isEmpty());
        assertNull(v.file());
        assertEquals(java.util.List.of(0.0, 0.0), v.shapes().get(0).points());
        assertEquals(0.98, v.shapes().get(0).radius(), 0);
        assertEquals(0xFF0D1029, v.shapes().get(0).color());
        assertEquals(270, v.shapes().get(1).to(), 0);
        assertEquals(0x80FF0000, v.shapes().get(3).color());
        assertEquals(VisualDef.IconShape.Form.GLOW, v.shapes().get(4).form());
        String many = "{\"disc\":[0,0,1]},".repeat(64);
        for (String bad : new String[]{"", "{}", "{\"disc\":[0,0]}", "{\"disc\":[0,0,0]}", "{\"disc\":[0,0,1],\"glow\":[0,0,1]}", "{\"curve\":[1,2,3]}", "{\"polygon\":[0,0,1,1]}",
                "{\"ring\":[0,0,9]}", "{\"curve\":[0,0,1,1],\"width\":0}", "3", many + "{\"disc\":[0,0,1]}"})
            assertThrows(bad, IllegalArgumentException.class, () -> VisualDef.parse("{\"type\":\"icon\",\"target\":\"a\",\"shapes\":[" + bad + "]}", "mymod"));
        assertThrows(IllegalArgumentException.class, () -> VisualDef.parse("{\"type\":\"icon\",\"target\":\"a\",\"image\":\"a.png\",\"shapes\":[{\"disc\":[0,0,1]}]}", "mymod"));
    }
}
