package cc.vsync.pokebyte.pokemon.type;

import cc.vsync.pokebyte.pokemon.Pokemon;

public class Fire extends Pokemon {
	public Fire(String name, int maxHealth, int attackPower, String evolution, int evolutionLevel) {
		super(name, maxHealth, attackPower, evolution, evolutionLevel);
	}

	@Override
	public Pokemon createNew() {
		return new Fire(getName(), getMaxHealth(), getAttackPower(), getEvolution(), getEvolutionLevel());
	}

	@Override
	public String getSpecialMove() {
		return "Ember";
	}

	@Override
	public int getSpecialBonus(Pokemon target) {
		return specialBonus(target instanceof Grass, target instanceof Water);
	}
}
