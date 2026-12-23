package net.notaglitch.solarsim.api.client;

/**
 * A mod's words in the player's language, from assets/lang/&lt;language&gt;.json: one flat object of keys and texts, named like
 * en_us.json or de.json. What a language lacks comes from its shorter name (pt_br, then pt), then en_us, then en, then the key itself.
 */
public interface ModTexts {
    /** the player's language, such as en_us */
    String language();

    /** {0}, {1} and so on in the text are filled with the arguments */
    String get(String key, Object... arguments);

    boolean has(String key);
}
