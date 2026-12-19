package dev.suspicion.module.client;

import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import dev.suspicion.module.ModuleManager;
import dev.suspicion.setting.StringSetting;

import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

public class FriendsList extends Module {
    private final StringSetting friends = add(new StringSetting(
            "Friends", "Nazwy graczy oddzielone przecinkiem", ""));

    public FriendsList() {
        super("Friends List", Category.CLIENT);
    }

    public static boolean isFriend(String name) {
        FriendsList module = ModuleManager.INSTANCE.get(FriendsList.class);
        return module != null && module.isEnabled()
                && module.names().contains(name.toLowerCase(Locale.ROOT));
    }

    private Set<String> names() {
        return Arrays.stream(friends.getValue().split(","))
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .map(value -> value.toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());
    }
}
