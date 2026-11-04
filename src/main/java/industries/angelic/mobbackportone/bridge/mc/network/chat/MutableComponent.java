package industries.angelic.mobbackportone.bridge.mc.network.chat;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.util.StatCollector;

import industries.angelic.mobbackportone.bridge.annotation.Mirrors;

@Mirrors("net/minecraft/network/chat/MutableComponent")
public class MutableComponent implements Component {

    private final String key;
    private final boolean translate;
    private final List<Component> siblings = new ArrayList<>();

    private MutableComponent(String key, boolean translate) {
        this.key = key;
        this.translate = translate;
    }

    static MutableComponent translatable(String key) {
        return new MutableComponent(key, true);
    }

    static MutableComponent literal(String text) {
        return new MutableComponent(text, false);
    }

    /** append(Component) */
    public MutableComponent m_7220_(Component sibling) {
        siblings.add(sibling);
        return this;
    }

    /** append(String) */
    public MutableComponent m_130946_(String text) {
        return m_7220_(literal(text));
    }

    @Override
    public String getString() {
        StringBuilder text = new StringBuilder(translate ? StatCollector.translateToLocal(key) : key);
        for (Component sibling : siblings) text.append(sibling.getString());
        return text.toString();
    }

    @Override
    public String toString() {
        return getString();
    }
}
