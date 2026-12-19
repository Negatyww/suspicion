package dev.suspicion.module.client;

import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import dev.suspicion.module.ModuleManager;
import dev.suspicion.setting.StringSetting;

import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

public class TargetList extends Module {
    private final StringSetting targets = add(new StringSetting(
            "Targets", "Nazwy graczy oddzielone przecinkiem (puste = wszyscy)", ""));

    public TargetList() {
        super("Target List", Category.CLIENT);
    }

    public static boolean shouldTarget(String name) {
        TargetList module = ModuleManager.INSTANCE.get(TargetList.class);
        if (module == null || !module.isEnabled()) {
            return true;
        }
        Set<String> names = module.names();
        return names.isEmpty() || names.contains(name.toLowerCase(Locale.ROOT));
    }

    private Set<String> names() {
        return Arrays.stream(targets.getValue().split(","))
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .map(value -> value.toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());
    }
}
