package com.example.library;

import com.example.library.gui.LibraryApp;
import com.example.library.service.LibraryService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import javax.swing.*;

@SpringBootApplication
public class LibraryApplication {
	public static void main(String[] args) {
		System.setProperty("java.awt.headless", "false");
		var context = SpringApplication.run(LibraryApplication.class, args);

		SwingUtilities.invokeLater(()-> {
			LibraryService libraryService = context.getBean(LibraryService.class);
			LibraryApp app = new LibraryApp(libraryService);
			app.setVisible(true);
		});
	}
}
