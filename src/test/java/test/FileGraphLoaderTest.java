package test;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.pathfinder.FileGraphLoader;
import software.ulpgc.pathfinder.GraphContainer;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class FileGraphLoaderTest {
	@TempDir
	Path tmp;

	@Test
	void loadsGraphFromCsvFile() throws IOException {
		GraphContainer graph = load("A,B,1", "B,C,2", "A,D,4", "C,D,1");
		assertEquals(List.of("A", "B", "C"), graph.shortestPathBetween("A", "C"));
		assertEquals(3.0, graph.pathWeightBetween("A", "C"));
	}

	@Test
	void ignoresLinesWithWrongNumberOfFields() throws IOException {
		GraphContainer graph = load("A,B,1", "B,C", "C,D,1,extra");
		assertEquals(1.0, graph.pathWeightBetween("A", "B"));
		assertThrows(IllegalArgumentException.class, () -> graph.pathWeightBetween("B", "C"));
	}

	@Test
	void ignoresLinesWithInvalidWeight() throws IOException {
		GraphContainer graph = load("A,B,1", "B,C,lejos");
		assertEquals(List.of("A", "B"), graph.shortestPathBetween("A", "B"));
		assertThrows(IllegalArgumentException.class, () -> graph.shortestPathBetween("A", "C"));
	}

	@Test
	void failsWhenFileDoesNotExist() {
		File missing = tmp.resolve("no-existe.csv").toFile();
		assertThrows(IOException.class, () -> new FileGraphLoader(missing).load());
	}

	private GraphContainer load(String... lines) throws IOException {
		Path file = tmp.resolve("graph.csv");
		Files.write(file, List.of(lines));
		return new FileGraphLoader(file.toFile()).load();
	}
}
