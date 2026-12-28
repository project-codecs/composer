package com.codex.composer.api.v1.registry.lazy;

//? if >=1.21.11 {
/*import net.fabricmc.fabric.api.gamerule.v1.GameRuleBuilder;
import net.minecraft.registry.Registries;
import net.minecraft.world.rule.GameRule;
import net.minecraft.world.rule.GameRuleCategory;

public class DeferredGameRuleRegistry extends BaseDeferredRegistry<GameRule<?>> {
    public DeferredGameRuleRegistry(String modId) {
        super(Registries.GAME_RULE, modId);
    }

    public <T> GameRule<T> register(String name,GameRuleBuilder<T> builder) {
        return builder.buildAndRegister(id(name));
    }

    public GameRule<Boolean> registerBoolean(String name, GameRuleCategory category, boolean defaultValue) {
        return register(name, GameRuleBuilder.forBoolean(defaultValue).category(category));
    }

    public GameRule<Integer> registerInt(String name, GameRuleCategory category, int defaultValue) {
        return register(name, GameRuleBuilder.forInteger(defaultValue).category(category));
    }

    public GameRule<Integer> registerInt(String name, GameRuleCategory category, int defaultValue, int min, int max) {
        return register(name, GameRuleBuilder.forInteger(defaultValue).range(min, max).category(category));
    }
}
*///?} else {
import net.fabricmc.fabric.api.gamerule.v1.GameRuleFactory;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleRegistry;
import net.minecraft.world.GameRules;

public class DeferredGameRuleRegistry extends EmptyDeferredRegistry {
    public DeferredGameRuleRegistry(String modId) {
        super(modId);
    }

    public <T extends GameRules.Rule<T>> GameRules.Key<T> register(String name, GameRules.Category category, GameRules.Type<T> type) {
        return GameRuleRegistry.register(id(name).toString(), category, type);
    }

    public GameRules.Key<GameRules.BooleanRule> registerBoolean(String name, GameRules.Category category, boolean defaultValue) {
        return register(name, category, GameRuleFactory.createBooleanRule(defaultValue));
    }

    public GameRules.Key<GameRules.IntRule> registerInt(String name, GameRules.Category category, int defaultValue) {
        return register(name, category, GameRuleFactory.createIntRule(defaultValue));
    }

    public GameRules.Key<GameRules.IntRule> registerInt(String name, GameRules.Category category, int defaultValue, int min, int max) {
        return register(name, category, GameRuleFactory.createIntRule(defaultValue, min, max));
    }
}
//?}