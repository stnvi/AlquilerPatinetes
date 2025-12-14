module AP_IvánTorresSierra {
	requires javafx.controls;
	requires java.sql;
	requires javafx.fxml;
	requires java.desktop;
	requires javafx.graphics;
	
	opens alquiler_patinetes to javafx.graphics, javafx.fxml;
}
