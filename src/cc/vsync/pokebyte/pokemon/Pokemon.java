package cc.vsync.pokebyte.pokemon;

public abstract class Pokemon {
	private final String name;
	private final int maxHealth;
	private int attackPower;
	private final String evolution;
	private final int evolutionLevel;
	private int health;
	private int level = 1;

	protected Pokemon(String name, int maxHealth, int attackPower, String evolution, int evolutionLevel) {
		this.name = name;
		this.maxHealth = maxHealth;
		this.health = maxHealth;
		this.attackPower = attackPower;
		this.evolution = evolution;
		this.evolutionLevel = evolutionLevel;
	}

	public int calculateDamage(int moveDamage) {
		return attackPower + moveDamage;
	}

	public abstract void attack(Pokemon target, int moveDamage);

	public void takeDamage(int amount) {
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
