package cc.vsync.pokebyte.pokemon;

import cc.vsync.pokebyte.Utility;

public abstract class Pokemon {
	private final String name;
	private final int maxHealth;
	private int attackPower;
	private final String evolution;
	private final int evolutionLevel;
	private int health;
	private int level = 1;

	protected Pokemon(String name, int maxHealth, int attackPower, String evolution, int evolutionLevel) {
		if (name == null || name.isBlank() || maxHealth <= 0 || attackPower <= 0) {
			Utility.showError("Invalid Pokémon data. A missing name defaults to Unknown and invalid stats default to 1.");
			if (name == null || name.isBlank()) {
				name = "Unknown";
			}
			maxHealth = Math.max(1, maxHealth);
			attackPower = Math.max(1, attackPower);
		}
		if (evolution == null || (evolution.isEmpty() ? evolutionLevel != 0 : evolution.isBlank() || evolutionLevel < 2)) {
			Utility.showError("Invalid evolution data for " + name + ". Evolution has been disabled.");
			evolution = "";
			evolutionLevel = 0;
		}

		this.name = name;
		this.maxHealth = maxHealth;
		this.health = maxHealth;
		this.attackPower = attackPower;
		this.evolution = evolution;
		this.evolutionLevel = evolutionLevel;
	}

	public int calculateDamage(int moveDamage) {
		if (moveDamage < 0) {
			Utility.showError("Move damage cannot be negative.");
			return 0;
		}
		return attackPower + moveDamage;
	}

	public abstract void attack(Pokemon target, int moveDamage);

	public void takeDamage(int amount) {
		if (amount < 0) {
			Utility.showError("Damage cannot be negative.");
			return;
		}
		health = Math.max(0, health - amount);
	}

	public void heal() {
		health = maxHealth;
	}

	public boolean isAlive() {
		return health > 0;
	}

	public void levelUp() {
		level++;
		attackPower += 2;
	}

	public boolean canEvolve() {
		return !evolution.isEmpty() && level >= evolutionLevel;
	}

	public String getDescription() {
		return String.format("%s (Lv. %d) | HP %d/%d | Attack %d", name, level, health, maxHealth, attackPower);
	}

	public String getName() {
		return name;
	}

	public int getLevel() {
		return level;
	}

	public int getHealth() {
		return health;
	}

	public int getMaxHealth() {
		return maxHealth;
	}

	public int getAttackPower() {
		return attackPower;
	}

	public String getEvolution() {
		return evolution;
	}

	public int getEvolutionLevel() {
		return evolutionLevel;
	}
}
