package dao;

import java.util.ArrayList;

import model.Agent;
import model.User;

/**
 * Login accounts (users table) and agent profiles (agents table).
 * Implemented by mysql.MySqlUserDao. The services only know this interface.
 */
public interface UserDao {

	User findByUsername(String username);

	User findById(int userId);

	ArrayList<User> getAllUsers();

	/** Saves a new login account with a temporary password. Returns the new user_id, or 0 if it failed. */
	int addAccount(String username, String passwordHash, String role, int createdBy);

	/** Deletes the login account and, for an agent, its profile too. */
	boolean deleteAccount(int userId);

	/**
	 * What an agent still owns, as an array of 4 counts:
	 * [0] properties, [1] clients, [2] viewings, [3] deals. All zero for an Admin.
	 */
	int[] countAgentRecords(int userId);

	/** How many accounts this user created (created_by). */
	int countCreatedAccounts(int userId);

	boolean setActive(int userId, boolean active);

	/** mustChange = true for a temporary password that must be changed at the next login. */
	boolean updatePassword(int userId, String passwordHash, boolean mustChange);

	Agent findAgentByUserId(int userId);

	ArrayList<Agent> getAllAgents();

	boolean addAgent(Agent agent);

	boolean updateAgent(Agent agent);
}
