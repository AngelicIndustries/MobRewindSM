package industries.angelic.mobbackportone.bridge.mc.network.chat;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

/** 1.20 text, resolved to a plain string where 1.7.10 shows it. */
@Mirrors("net/minecraft/network/chat/Component")
public interface Component {

    /** The text in the current language. */
    String getString();

    /** translatable(String) */
    static MutableComponent m_237115_(String key) {
        return MutableComponent.translatable(key);
    }

    /** literal(String) */
    static MutableComponent m_237113_(String text) {
        return MutableComponent.literal(text);
    }

    /** empty() */
    static MutableComponent m_237119_() {
        return MutableComponent.literal("");
    }
}
