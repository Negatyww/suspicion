package dev.suspicion.module.client;

import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import dev.suspicion.module.ModuleManager;
import dev.suspicion.setting.StringSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.LiteralTextContent;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.text.TextContent;
import net.minecraft.text.TranslatableTextContent;

public class NickProtect extends Module {
    private static NickProtect cached;

    private final StringSetting nick = add(new StringSetting("Nick", "Nick pokazywany lokalnie", "Player"));

    public NickProtect() {
        super("NickProtect", Category.CLIENT);
    }

    private static NickProtect module() {
        if (cached == null) {
            cached = ModuleManager.INSTANCE.get(NickProtect.class);
        }
        return cached;
    }

    public static String apply(String name) {
        NickProtect module = module();
        if (module == null || !module.isEnabled()) {
            return name;
        }
        return module.nick.getValue();
    }

    public static Text replaceText(Text text) {
        NickProtect module = module();
        if (module == null || !module.isEnabled()) {
            return text;
        }
        String real = realName();
        String nick = module.nick.getValue();
        if (real == null || real.isEmpty() || nick.isEmpty() || !text.getString().contains(real)) {
            return text;
        }
        return replacePart(text, real, nick);
    }

    private static MutableText replacePart(Text text, String real, String nick) {
        TextContent content = text.getContent();
        MutableText result;

        if (content instanceof LiteralTextContent literal) {
            result = Text.literal(literal.string().replace(real, nick));
        } else if (content instanceof TranslatableTextContent translatable) {
            Object[] args = translatable.getArgs();
            Object[] replacedArgs = new Object[args.length];
            for (int i = 0; i < args.length; i++) {
                if (args[i] instanceof Text argText) {
                    replacedArgs[i] = replacePart(argText, real, nick);
                } else {
                    replacedArgs[i] = args[i];
                }
            }
            result = Text.translatable(translatable.getKey(), replacedArgs);
        } else {
            result = Text.literal(text.getString().replace(real, nick));
            result.setStyle(text.getStyle());
            return result;
        }

        result.setStyle(text.getStyle());
        for (Text sibling : text.getSiblings()) {
            result.append(replacePart(sibling, real, nick));
        }
        return result;
    }

    private static String realName() {
        MinecraftClient client = MinecraftClient.getInstance();
        return client.player == null ? null : client.player.getGameProfile().getName();
    }
}
