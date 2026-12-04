package mysql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

import model.Agent;
import model.User;

import dao.DBConnection;
import dao.UserDao;

/**
 * UserDAO - handles login accounts (users table) and agent profiles (agents table).
 * Every query uses a PreparedStatement with ? so typed text can never change the SQL.
 */
public class MySqlUserDao extends MySqlBaseDao implements UserDao {

	@Override
	public User findByUsername(String username) {
		Connection conn = DBConnection.getConnection();
		if (conn == null) {
			return null;
		}
		try {
			PreparedStatement ps = conn.prepareStatement("SELECT * FROM users WHERE username = ?");
			ps.setString(1, username);
			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				return toUser(rs);
			}
		} catch (SQLException e) {
			printError("Find user", e);
		} finally {
			close(conn);
		}
		return null;
	}

	@Override
	public User findById(int userId) {
		Connection conn = DBConnection.getConnection();
		if (conn == null) {
			return null;
		}
		try {
			PreparedStatement ps = conn.prepareStatement("SELECT * FROM users WHERE user_id = ?");
			ps.setInt(1, userId);
			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				return toUser(rs);
			}
		} catch (SQLException e) {
			printError("Find user", e);
		} finally {
			close(conn);
		}
		return null;
	}

	/** Every account, the Owner first, then Admins, then Agents. */
	@Override
	public ArrayList<User> getAllUsers() {
		ArrayList<User> users = new ArrayList<User>();
		Connection conn = DBConnection.getConnection();
		if (conn == null) {
			return users;
		}
		try {
			// active accounts first, deactivated ones at the bottom
			PreparedStatement ps = conn.prepareStatement("SELECT * FROM users ORDER BY is_active DESC, role, username");
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				users.add(toUser(rs));
			}
		} catch (SQLException e) {
			printError("Get users", e);
		} finally {
			close(conn);
		}
		return users;
	}

	private User toUser(ResultSet rs) throws SQLException {
		return new User(rs.getInt("user_id"), rs.getString("username"), rs.getString("password_hash"),
				rs.getString("role"), rs.getBoolean("is_active"), rs.getBoolean("must_change_password"),
				rs.getInt("created_by"));
	}

	@Override
	public boolean setActive(int userId, boolean active) {
		Connection conn = DBConnection.getConnection();
		if (conn == null) {
			return false;
		}
		try {
			PreparedStatement ps = conn.prepareStatement("UPDATE users SET is_active = ? WHERE user_id = ?");
			ps.setBoolean(1, active);
			ps.setInt(2, userId);
			return ps.executeUpdate() > 0;
		} catch (SQLException e) {
			printError("Change account status", e);
			return false;
		} finally {
			close(conn);
		}
	}

	@Override
	public boolean updatePassword(int userId, String passwordHash, boolean mustChange) {
		Connection conn = DBConnection.getConnection();
		if (conn == null) {
			return false;
		}
		try {
			PreparedStatement ps = conn.prepareStatement(
					"UPDATE users SET password_hash = ?, must_change_password = ? WHERE user_id = ?");
			ps.setString(1, passwordHash);
			ps.setBoolean(2, mustChange);
			ps.setInt(3, userId);
			return ps.executeUpdate() > 0;
		} catch (SQLException e) {
			printError("Reset password", e);
			return false;
		} finally {
			close(conn);
		}
	}

	/** Saves a new login account. Returns the new user_id, or 0 if it failed. */
	@Override
	public int addAccount(String username, String passwordHash, String role, int createdBy) {
		Connection conn = DBConnection.getConnection();
		if (conn == null) {
			return 0;
		}
		try {
			PreparedStatement ps = conn.prepareStatement(
					"INSERT INTO users (username, password_hash, role, must_change_password, created_by) "
							+ "VALUES (?, ?, ?, 1, ?)", // 1 = the temporary password must be changed at first login
					Statement.RETURN_GENERATED_KEYS);
			ps.setString(1, username);
			ps.setString(2, passwordHash);
			ps.setString(3, role);
			ps.setInt(4, createdBy);
			ps.executeUpdate();
			ResultSet keys = ps.getGeneratedKeys();
			if (keys.next()) {
				return keys.getInt(1);
			}
		} catch (SQLException e) {
			printError("Add account", e);
		} finally {
			close(conn);
		}
		return 0;
	}

	@Override
	public boolean deleteAccount(int userId) {
		Connection conn = DBConnection.getConnection();
		if (conn == null) {
			return false;
		}
		try {
			// both deletes succeed together or not at all
			conn.setAutoCommit(false);
			PreparedStatement psAgent = conn.prepareStatement("DELETE FROM agents WHERE user_id = ?");
			psAgent.setInt(1, userId);
			psAgent.executeUpdate(); // an Admin has no agent profile, so this can delete 0 rows
			PreparedStatement psUser = conn.prepareStatement("DELETE FROM users WHERE user_id = ?");
			psUser.setInt(1, userId);
			boolean deleted = psUser.executeUpdate() > 0;
			if (deleted) {
				conn.commit();
			} else {
				conn.rollback();
			}
			return deleted;
		} catch (SQLException e) {
			printError("Delete account", e);
			try {
				conn.rollback();
			} catch (SQLException e2) {
				printError("Undo delete account", e2);
			}
			return false;
		} finally {
			close(conn);
		}
	}

	@Override
	public int[] countAgentRecords(int userId) {
		int[] counts = new int[4];
		String[] tables = { "properties", "clients", "viewings", "deals" };
		Connection conn = DBConnection.getConnection();
		if (conn == null) {
			return counts;
		}
		try {
			for (int i = 0; i < tables.length; i++) {
				// the table names come from the array above, never from typed text
				PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM " + tables[i]
						+ " t JOIN agents a ON t.agent_id = a.agent_id WHERE a.user_id = ?");
				ps.setInt(1, userId);
				ResultSet rs = ps.executeQuery();
				if (rs.next()) {
					counts[i] = rs.getInt(1);
				}
			}
		} catch (SQLException e) {
			printError("Count agent records", e);
		} finally {
			close(conn);
		}
		return counts;
	}

	@Override
	public int countCreatedAccounts(int userId) {
		Connection conn = DBConnection.getConnection();
		if (conn == null) {
			return 0;
		}
		try {
			PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM users WHERE created_by = ?");
			ps.setInt(1, userId);
			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				return rs.getInt(1);
			}
		} catch (SQLException e) {
			printError("Count created accounts", e);
		} finally {
			close(conn);
		}
		return 0;
	}

	// ---------------- agent profiles ----------------

	@Override
	public Agent findAgentByUserId(int userId) {
		Connection conn = DBConnection.getConnection();
		if (conn == null) {
			return null;
		}
		try {
			PreparedStatement ps = conn.prepareStatement("SELECT * FROM agents WHERE user_id = ?");
			ps.setInt(1, userId);
			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				return toAgent(rs);
			}
		} catch (SQLException e) {
			printError("Find agent", e);
		} finally {
			close(conn);
		}
		return null;
	}

	@Override
	public ArrayList<Agent> getAllAgents() {
		ArrayList<Agent> agents = new ArrayList<Agent>();
		Connection conn = DBConnection.getConnection();
		if (conn == null) {
			return agents;
		}
		try {
			PreparedStatement ps = conn.prepareStatement("SELECT * FROM agents ORDER BY last_name, first_name");
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				agents.add(toAgent(rs));
			}
		} catch (SQLException e) {
			printError("Get agents", e);
		} finally {
			close(conn);
		}
		return agents;
	}

	@Override
	public boolean addAgent(Agent agent) {
		Connection conn = DBConnection.getConnection();
		if (conn == null) {
			return false;
		}
		try {
			PreparedStatement ps = conn.prepareStatement(
					"INSERT INTO agents (user_id, first_name, last_name, contact_number, email) VALUES (?, ?, ?, ?, ?)",
					Statement.RETURN_GENERATED_KEYS);
			ps.setInt(1, agent.getUserId());
			ps.setString(2, agent.getFirstName());
			ps.setString(3, agent.getLastName());
			ps.setString(4, agent.getContactNumber());
			ps.setString(5, agent.getEmail());
			ps.executeUpdate();
			ResultSet keys = ps.getGeneratedKeys();
			if (keys.next()) {
				agent.setAgentId(keys.getInt(1));
			}
			return true;
		} catch (SQLException e) {
			printError("Add agent", e);
			return false;
		} finally {
			close(conn);
		}
	}

	@Override
	public boolean updateAgent(Agent agent) {
		Connection conn = DBConnection.getConnection();
		if (conn == null) {
			return false;
		}
		try {
			PreparedStatement ps = conn.prepareStatement(
					"UPDATE agents SET first_name = ?, last_name = ?, contact_number = ?, email = ? WHERE agent_id = ?");
			ps.setString(1, agent.getFirstName());
			ps.setString(2, agent.getLastName());
			ps.setString(3, agent.getContactNumber());
			ps.setString(4, agent.getEmail());
			ps.setInt(5, agent.getAgentId());
			return ps.executeUpdate() > 0;
		} catch (SQLException e) {
			printError("Update agent", e);
			return false;
		} finally {
			close(conn);
		}
	}

	private Agent toAgent(ResultSet rs) throws SQLException {
		return new Agent(rs.getInt("agent_id"), rs.getInt("user_id"), rs.getString("first_name"),
				rs.getString("last_name"), rs.getString("contact_number"), rs.getString("email"));
	}
}
