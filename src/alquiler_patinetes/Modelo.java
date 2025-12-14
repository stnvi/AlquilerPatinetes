package alquiler_patinetes;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class Modelo {
	private Connection connect;
	private PreparedStatement preparedStatement = null;
	private ResultSet resultSet = null;

	public void conexionDB() throws Exception {
		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
			connect = DriverManager.getConnection("jdbc:mysql://localhost:3306/ALQUILERPATIN", "ivants", "admin123");
			System.out.println("✅ Conexión establecida correctamente.");
		} catch (ClassNotFoundException | SQLException e) {
			System.out.println("❌ Error al conectar a la base de datos:");
			e.printStackTrace();
			throw e;
		}
	}

	public void insertarRegistro(String dni, String nombre, String email, int telefono, String numSerie, LocalDate fechaRecogida, LocalDate fechaDevolucion) throws SQLException {
	    boolean existeUsuario = false;
	    String usuarioCheckSQL = "SELECT 1 FROM usuarios WHERE DNI = ?";
	    try (PreparedStatement stmtCheck = connect.prepareStatement(usuarioCheckSQL)) {
	        stmtCheck.setString(1, dni);
	        try (ResultSet rs = stmtCheck.executeQuery()) {
	            existeUsuario = rs.next();
	        }
	    }

	    if (!existeUsuario) {
	        String usuarioSQL = "INSERT INTO usuarios (DNI, nombreCompleto, email, telefono) VALUES (?, ?, ?, ?)";
	        try (PreparedStatement stmtUsuario = connect.prepareStatement(usuarioSQL)) {
	            stmtUsuario.setString(1, dni);
	            stmtUsuario.setString(2, nombre);
	            stmtUsuario.setString(3, email);
	            stmtUsuario.setInt(4, telefono);
	            stmtUsuario.executeUpdate();
	        }
	    }

	    String registroSQL = "INSERT INTO registro (DNI, numSerie, fechaRecog, fechaDev) VALUES (?, ?, ?, ?);";
	    try (PreparedStatement stmtRegistro = connect.prepareStatement(registroSQL)) {
	        stmtRegistro.setString(1, dni);
	        stmtRegistro.setInt(2, Integer.parseInt(numSerie));
	        stmtRegistro.setTimestamp(3, java.sql.Timestamp.valueOf(fechaRecogida.atStartOfDay()));
	        stmtRegistro.setTimestamp(4, java.sql.Timestamp.valueOf(fechaDevolucion.atStartOfDay()));
	        stmtRegistro.executeUpdate();
	    }
	}



	public ObservableList<AlquilerPatinete> buscarAlquileresPorDni(String dni) throws SQLException {
		ObservableList<AlquilerPatinete> alquileres = FXCollections.observableArrayList();
		System.out.println("🔍 Buscando DNI: [" + dni + "]");

		String query = "SELECT u.nombreCompleto, r.numSerie, r.fechaRecog, r.fechaDev " + "FROM usuarios u "
				+ "JOIN registro r ON u.DNI = r.DNI " + "WHERE u.DNI = ?";

		preparedStatement = connect.prepareStatement(query);
		preparedStatement.setString(1, dni);
		resultSet = preparedStatement.executeQuery();

		// Formateador para convertir de yyyy-MM-dd a dd/MM/yyyy (minúsculas)
		java.time.format.DateTimeFormatter formatterEntrada = java.time.format.DateTimeFormatter
				.ofPattern("yyyy-MM-dd");
		java.time.format.DateTimeFormatter formatterSalida = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");

		while (resultSet.next()) {
			String fechaRecogStr = resultSet.getString("fechaRecog");
			String fechaDevStr = resultSet.getString("fechaDev");

			// Eliminar la hora si viene en formato TIMESTAMP
			if (fechaRecogStr.contains(" ")) {
				fechaRecogStr = fechaRecogStr.split(" ")[0];
			}
			if (fechaDevStr.contains(" ")) {
				fechaDevStr = fechaDevStr.split(" ")[0];
			}

			// Convertir a LocalDate y formatear a dd/MM/yyyy
			java.time.LocalDate fechaRecog = java.time.LocalDate.parse(fechaRecogStr, formatterEntrada);
			java.time.LocalDate fechaDev = java.time.LocalDate.parse(fechaDevStr, formatterEntrada);

			alquileres.add(new AlquilerPatinete(resultSet.getString("nombreCompleto"), resultSet.getString("numSerie"),
					fechaRecog.format(formatterSalida), // dd/MM/yyyy
					fechaDev.format(formatterSalida) // dd/MM/yyyy
			));
		}

		System.out.println("📊 Registros encontrados: " + alquileres.size());
		closeConsulta();
		return alquileres;
	}

	public void eliminarRegistro(String dni, String numSerie) throws SQLException {
		// 1. Elimina el registro
		String deleteSQL = "DELETE FROM registro WHERE DNI = ? AND numSerie = ?";
		try (PreparedStatement stmt = connect.prepareStatement(deleteSQL)) {
			stmt.setString(1, dni);
			stmt.setInt(2, Integer.parseInt(numSerie));
			int filasAfectadas = stmt.executeUpdate();
			if (filasAfectadas > 0) {
				System.out.println("✅ Registro eliminado correctamente: DNI=" + dni + ", numSerie=" + numSerie);
			} else {
				System.out.println("⚠️ No se encontró el registro a eliminar.");
				return;
			}
		}

		// 2. Verifica si hay más registros para este DNI
		String checkSQL = "SELECT COUNT(*) as total FROM registro WHERE DNI = ?";
		try (PreparedStatement stmt = connect.prepareStatement(checkSQL)) {
			stmt.setString(1, dni);
			ResultSet rs = stmt.executeQuery();
			if (rs.next()) {
				int total = rs.getInt("total");
				if (total == 0) {
					// 3. Si no hay más registros, elimina el usuario
					String deleteUserSQL = "DELETE FROM usuarios WHERE DNI = ?";
					try (PreparedStatement stmtUser = connect.prepareStatement(deleteUserSQL)) {
						stmtUser.setString(1, dni);
						stmtUser.executeUpdate();
						System.out.println("✅ Usuario eliminado: DNI=" + dni + " (no tenía más registros)");
					}
				} else {
					System.out.println("ℹ️ El usuario " + dni + " tiene " + total + " registros más.");
				}
			}
		}
	}

	private void closeConsulta() {
		try {
			if (resultSet != null)
				resultSet.close();
			if (preparedStatement != null)
				preparedStatement.close();
		} catch (SQLException ignore) {
		}
	}

	public void closeConex() {
		try {
			if (connect != null)
				connect.close();
		} catch (SQLException ignore) {
		}
	}
}
