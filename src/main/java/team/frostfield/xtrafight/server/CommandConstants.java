package team.frostfield.xtrafight.server;

import net.minecraft.commands.CommandSourceStack;

import java.util.function.Predicate;

public interface CommandConstants {
    int OPERATOR = 2;
    int ADMIN = 1;

    Predicate<CommandSourceStack> IS_OPERATOR = commandSourceStack -> commandSourceStack.hasPermission(OPERATOR);
    Predicate<CommandSourceStack> IS_ADMIN = commandSourceStack -> commandSourceStack.hasPermission(ADMIN);
}
