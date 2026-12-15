package cc.vsync.pokebyte.pokemon.type;

import cc.vsync.pokebyte.pokemon.Pokemon;

public class Water extends Pokemon {
	public Water(String name, int maxHealth, int attackPower, String evolution, int evolutionLevel) {
		super(name, maxHealth, attackPower, evolution, evolutionLevel);
	}

	@Override
	public Pokemon createNew() {
		return new Water(getName(), getMaxHealth(), getAttackPower(), getEvolution(), getEvolutionLevel());
	}

	@Override
	public String getSpecialMove() {
		return "Water Gun";
	}

	@Override
	public int getSpecialBonus(Pokemon target) {
		return specialBonus(target instanceof Fire, target instanceof Grass);
	}
}
