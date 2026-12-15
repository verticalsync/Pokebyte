package cc.vsync.pokebyte.pokemon.type;

import cc.vsync.pokebyte.pokemon.Pokemon;

public class Electric extends Pokemon {
	public Electric(String name, int maxHealth, int attackPower, String evolution, int evolutionLevel) {
		super(name, maxHealth, attackPower, evolution, evolutionLevel);
	}

	@Override
	public Pokemon createNew() {
		return new Electric(getName(), getMaxHealth(), getAttackPower(), getEvolution(), getEvolutionLevel());
	}

	@Override
	public String getSpecialMove() {
		return "Thunder Shock";
	}

	@Override
	public int getSpecialBonus(Pokemon target) {
		return specialBonus(target instanceof Water, target instanceof Grass);
	}
}
