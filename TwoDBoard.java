package finalproject;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.HashSet;
import java.util.Set;
import java.util.Random;

//Abstract class for game objects
abstract class GameObject implements Serializable {
	private static final long serialVersionUID = 1L;

	protected final int x;
	protected final int y;

	public GameObject(int x, int y) {
		this.x = x;
		this.y = y;
	}

	public int getX() {
		return x;
	}

	public int getY() {
		return y;
	}
}

//Abstract class for drawable objects
abstract class DrawableObject extends GameObject implements Drawable {
	public DrawableObject(int x, int y) {
		super(x, y);
	}

	// Abstract draw method
	public abstract void draw(Graphics g, int cellSize, int offsetX, int offsetY);
}

//Interface for drawable objects
interface Drawable {
	void draw(Graphics g, int cellSize, int offsetX, int offsetY);
}

public class TwoDBoard extends JFrame implements Serializable {

	private static final long serialVersionUID = 1L;

	private static final int GRID_SIZE = 32;
	private static final int CELL_SIZE = 400 / GRID_SIZE; // Adjusted based on grid size
	private static final int WALL_COUNT = 256;
	private static final int GOLD_NUGGET_COUNT = 16;
	private static final int EMERALD_COUNT = 16;
	private static final int DIAMOND_COUNT = 16;
	private static final int SPIDER_COUNT = 16;
	private static final int MINE_COUNT = 16;

	private boolean[][] walls;
	private GoldNugget[] goldNuggets;
	private Emerald[] emeralds;
	private Diamond[] diamonds;
	private Spider[] spiders;
	private Mine[] mines;
	private int startX;
	private int startY;
	private int exitX;
	private int exitY;
	private Set<Point> occupiedCells;

	private static class GoldNugget extends DrawableObject {
		public GoldNugget(int x, int y) {
			super(x, y);
		}

		@Override
		public void draw(Graphics g, int cellSize, int offsetX, int offsetY) {
			drawCircle(g, offsetX + x * cellSize, offsetY + y * cellSize, cellSize, cellSize);
		}
	}

	private static class Emerald extends DrawableObject {
		public Emerald(int x, int y) {
			super(x, y);
		}

		@Override
		public void draw(Graphics g, int cellSize, int offsetX, int offsetY) {
			drawRhombus(g, offsetX + x * cellSize, offsetY + y * cellSize, cellSize, cellSize);
		}
	}

	private static class Diamond extends DrawableObject {
		public Diamond(int x, int y) {
			super(x, y);
		}

		@Override
		public void draw(Graphics g, int cellSize, int offsetX, int offsetY) {
			drawPentagon(g, offsetX + x * cellSize, offsetY + y * cellSize, cellSize, cellSize);
		}
	}

	private static class Spider extends GameObject {
		public Spider(int x, int y) {
			super(x, y);
		}

		// Draw spider with 8 lines
		public void drawSpider(Graphics g, int cellSize, int offsetX, int offsetY) {
			int spiderSize = cellSize / 2; // Size of the spider
			int spiderLegLength = cellSize / 4; // Length of each spider leg

			// Draw spider body (circle)
			g.fillOval(offsetX + x * cellSize, offsetY + y * cellSize, spiderSize, spiderSize);

			// Draw spider legs (8 lines)
			for (int i = 0; i < 8; i++) {
				double angle = Math.toRadians(i * 45);
				int legStartX = offsetX + x * cellSize + spiderSize / 2;
				int legStartY = offsetY + y * cellSize + spiderSize / 2;
				int legEndX = (int) (legStartX + spiderLegLength * Math.cos(angle));
				int legEndY = (int) (legStartY + spiderLegLength * Math.sin(angle));
				g.drawLine(legStartX, legStartY, legEndX, legEndY);
			}
		}
	}

	private static class Mine extends GameObject {
		public Mine(int x, int y) {
			super(x, y);
		}

		// Draw mine with semi-circle and dark outline
		public void drawMine(Graphics g, int cellSize, int offsetX, int offsetY) {
			int mineSize = cellSize / 2; // Size of the mine

			// Draw dark outline
			g.setColor(Color.BLACK);
			g.drawArc(offsetX + x * cellSize, offsetY + y * cellSize, mineSize, mineSize, 0, 180);

			// Draw filled semi-circle
			g.setColor(Color.DARK_GRAY);
			g.fillArc(offsetX + x * cellSize, offsetY + y * cellSize, mineSize, mineSize, 0, 180);
		}
	}

	private static void drawCircle(Graphics g, int x, int y, int width, int height) {
		g.fillOval(x, y, width, height);
	}

	// Utility method to draw a rhombus
	private static void drawRhombus(Graphics g, int x, int y, int width, int height) {
		int[] xPoints = { x, x + width / 2, x + width, x + width / 2 };
		int[] yPoints = { y + height / 2, y, y + height / 2, y + height };
		g.fillPolygon(xPoints, yPoints, 4);
	}

	private static void drawPentagon(Graphics g, int x, int y, int width, int height) {
		int[] xPoints = { x + width / 2, x + (int) (width * 0.95), x + (int) (width * 0.70), x + (int) (width * 0.30),
				x + (int) (width * 0.05) };
		int[] yPoints = { y, y + (int) (height * 0.35), y + height, y + height, y + (int) (height * 0.35) };
		g.fillPolygon(xPoints, yPoints, 5);
	}

	public TwoDBoard() {
		setTitle("2D-Board");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		JFrame menuFrame = new JFrame("Menu");
		menuFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		menuFrame.setSize(300, 150);
		menuFrame.setLocationRelativeTo(null); // Center the menu frame

		// Create menu panel
		JPanel menuPanel = new JPanel();
		menuFrame.add(menuPanel);

		// Create "Design" button
		JButton designButton = new JButton("Design");
		menuPanel.add(designButton);

		// Create "Load" button
		JButton loadButton = new JButton("Load");
		menuPanel.add(loadButton);

		// Add action listeners to buttons
		designButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				// Handle "Design" button action
				menuFrame.dispose(); // Close the menu frame
				createGrid(); // Create the main grid window
			}
		});

		loadButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				// Handle "Load" menu item action
				loadBoardData();
			}
		});

		// Set the menu frame visibility
		menuFrame.setVisible(true);

		occupiedCells = new HashSet<>();

	}

	private void loadBoardData() {
		try (ObjectInputStream inputStream = new ObjectInputStream(new FileInputStream("boardData.ser"))) {
			// Load the board data
			walls = (boolean[][]) inputStream.readObject();
			goldNuggets = (GoldNugget[]) inputStream.readObject();
			emeralds = (Emerald[]) inputStream.readObject();
			diamonds = (Diamond[]) inputStream.readObject();
			spiders = (Spider[]) inputStream.readObject();
			mines = (Mine[]) inputStream.readObject();
			Point start = (Point) inputStream.readObject();
	        Point exit = (Point) inputStream.readObject();
	        startX = start.x;
	        startY = start.y;
	        exitX = exit.x;
	        exitY = exit.y;
			
			// Repaint the grid to reflect the loaded data
			repaint();

			// Display the loaded board in a separate JFrame
			displayLoadedBoard(walls, goldNuggets, emeralds, diamonds, spiders, mines, start, exit);

			JOptionPane.showMessageDialog(this, "Board data loaded successfully");
		} catch (FileNotFoundException e) {
			JOptionPane.showMessageDialog(this, "No board data file found");
		} catch (IOException | ClassNotFoundException e) {
			e.printStackTrace();
			JOptionPane.showMessageDialog(this, "Error loading board data");
		}
	}

	// New method to display the loaded board in a separate JFrame
	private void displayLoadedBoard(boolean[][] loadedWalls, GoldNugget[] loadedgoldNuggets, Emerald[] loadedEmeralds,
			Diamond[] loadedDiamonds, Spider[] loadedSpiders, Mine[] loadedMines, Point loadedStart, Point loadedExit) {
		JFrame loadedBoardFrame = new JFrame("Loaded Board");
		loadedBoardFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		loadedBoardFrame.setSize(550, 550);

		JPanel loadedGridPanel = new JPanel() {
			@Override
			protected void paintComponent(Graphics g) {
				super.paintComponent(g);
				// Calculate the offset to center the loaded grid
				int offsetX = (getWidth() - CELL_SIZE * GRID_SIZE) / 2;
				int offsetY = (getHeight() - CELL_SIZE * GRID_SIZE) / 2;

				// Draw the loaded grid with white cells
				for (int i = 0; i < GRID_SIZE; i++) {
					for (int j = 0; j < GRID_SIZE; j++) {
						int x = offsetX + i * CELL_SIZE;
						int y = offsetY + j * CELL_SIZE;

						// Draw white cell
						g.setColor(Color.LIGHT_GRAY);
						g.fillRect(x, y, CELL_SIZE, CELL_SIZE);

						// Draw walls only on the specified sides
						g.setColor(Color.BLACK);
						if (loadedWalls[i][j]) {
							if (i > 0 && loadedWalls[i - 1][j]) { // Wall to the left
								g.fillRect(x, y, 1, CELL_SIZE);
							}
							if (j > 0 && loadedWalls[i][j - 1]) { // Wall to the top
								g.fillRect(x, y, CELL_SIZE, 1);
							}
							if (i < GRID_SIZE - 1 && loadedWalls[i + 1][j]) { // Wall to the right
								g.fillRect(x + CELL_SIZE - 1, y, 1, CELL_SIZE);
							}
							if (j < GRID_SIZE - 1 && loadedWalls[i][j + 1]) { // Wall to the bottom
								g.fillRect(x, y + CELL_SIZE - 1, CELL_SIZE, 1);
							}
						}
					}
				}
				
				// Draw the start point in blue
	            g.setColor(Color.BLUE);
	            drawCircle(g, offsetX + loadedStart.x * CELL_SIZE, offsetY + loadedStart.y * CELL_SIZE, CELL_SIZE, CELL_SIZE);

	            // Draw the exit point in red
	            g.setColor(Color.RED);
	            drawCircle(g, offsetX + loadedExit.x * CELL_SIZE, offsetY + loadedExit.y * CELL_SIZE, CELL_SIZE, CELL_SIZE);
				
				// Draw gold bars
				g.setColor(Color.YELLOW);
				for (GoldNugget goldNugget : loadedgoldNuggets) {
					int x = offsetX + goldNugget.getX() * CELL_SIZE;
					int y = offsetY + goldNugget.getY() * CELL_SIZE;
					drawCircle(g, x, y, CELL_SIZE, CELL_SIZE);
				}

				// Draw emeralds
				g.setColor(Color.GREEN);
				for (Emerald emerald : loadedEmeralds) {
					int x = offsetX + emerald.getX() * CELL_SIZE;
					int y = offsetY + emerald.getY() * CELL_SIZE;
					drawRhombus(g, x, y, CELL_SIZE, CELL_SIZE);
				}

				// Draw diamonds
				g.setColor(Color.CYAN);
				for (Diamond diamond : loadedDiamonds) {
					int x = offsetX + diamond.getX() * CELL_SIZE;
					int y = offsetY + diamond.getY() * CELL_SIZE;
					drawPentagon(g, x, y, CELL_SIZE, CELL_SIZE);
				}

				// Draw spiders
				g.setColor(Color.RED);
				for (Spider spider : loadedSpiders) {
					spider.drawSpider(g, CELL_SIZE, offsetX, offsetY);
				}

				// Draw mines
				g.setColor(Color.DARK_GRAY);
				for (Mine mine : loadedMines) {
					mine.drawMine(g, CELL_SIZE, offsetX, offsetY);
				}

				// Draw the thicker outside borders of the loaded grid in black
				g.setColor(Color.BLACK);
				g.drawRect(offsetX, offsetY, CELL_SIZE * GRID_SIZE - 1, CELL_SIZE * GRID_SIZE - 1);

			}
		};

		// Set the preferred size of the loaded grid panel
		loadedGridPanel.setPreferredSize(new Dimension(550, 550));

		// Use BorderLayout to center the loaded grid
		loadedBoardFrame.setLayout(new BorderLayout());
		loadedBoardFrame.add(loadedGridPanel, BorderLayout.CENTER);

		// Set the loaded board data
		loadedBoardFrame.setTitle("Loaded Board");
		loadedBoardFrame.setVisible(true);
	}

	private void createGrid() {
		setTitle("2D-Board");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		walls = new boolean[GRID_SIZE][GRID_SIZE];
		emeralds = new Emerald[EMERALD_COUNT];
		diamonds = new Diamond[DIAMOND_COUNT];
		addRandomWalls();
		addRandomGoldNuggets();
		addRandomEmeralds();
		addRandomDiamonds();
		addRandomSpiders();
		addRandomMines();
		addStartAndExitPoints();

		JPanel gridPanel = new JPanel() {
			@Override
			protected void paintComponent(Graphics g) {
				super.paintComponent(g);

				// Calculate the offset to center the grid
				int offsetX = (getWidth() - CELL_SIZE * GRID_SIZE) / 2;
				int offsetY = (getHeight() - CELL_SIZE * GRID_SIZE) / 2;

				// Draw the grid with white cells
				for (int i = 0; i < GRID_SIZE; i++) {
					for (int j = 0; j < GRID_SIZE; j++) {
						int x = offsetX + i * CELL_SIZE;
						int y = offsetY + j * CELL_SIZE;

						// Draw white cell
						g.setColor(Color.LIGHT_GRAY);
						g.fillRect(x, y, CELL_SIZE, CELL_SIZE);

						// Draw walls only on the specified sides
						g.setColor(Color.BLACK);
						if (walls[i][j]) {
							if (i > 0 && walls[i - 1][j]) { // Wall to the left
								g.fillRect(x, y, 1, CELL_SIZE);
							}
							if (j > 0 && walls[i][j - 1]) { // Wall to the top
								g.fillRect(x, y, CELL_SIZE, 1);
							}
							if (i < GRID_SIZE - 1 && walls[i + 1][j]) { // Wall to the right
								g.fillRect(x + CELL_SIZE - 1, y, 1, CELL_SIZE);
							}
							if (j < GRID_SIZE - 1 && walls[i][j + 1]) { // Wall to the bottom
								g.fillRect(x, y + CELL_SIZE - 1, CELL_SIZE, 1);
							}
						}
					}
				}
				
				// Draw the start point in blue
	            g.setColor(Color.BLUE);
	            drawCircle(g, offsetX + startX * CELL_SIZE, offsetY + startY * CELL_SIZE, CELL_SIZE, CELL_SIZE);

	            // Draw the exit point in red
	            g.setColor(Color.RED);
	            drawCircle(g, offsetX + exitX * CELL_SIZE, offsetY + exitY * CELL_SIZE, CELL_SIZE, CELL_SIZE);

				
				
				// Draw gold bars
				g.setColor(Color.YELLOW);
				for (GoldNugget goldNugget : goldNuggets) {
					int x = offsetX + goldNugget.getX() * CELL_SIZE;
					int y = offsetY + goldNugget.getY() * CELL_SIZE;
					drawCircle(g, x, y, CELL_SIZE, CELL_SIZE);
				}

				// Draw emeralds
				g.setColor(Color.GREEN);
				for (Emerald emerald : emeralds) {
					int x = offsetX + emerald.getX() * CELL_SIZE;
					int y = offsetY + emerald.getY() * CELL_SIZE;
					drawRhombus(g, x, y, CELL_SIZE, CELL_SIZE);
				}

				// Draw diamonds
				g.setColor(Color.CYAN);
				for (Diamond diamond : diamonds) {
					int x = offsetX + diamond.getX() * CELL_SIZE;
					int y = offsetY + diamond.getY() * CELL_SIZE;
					drawPentagon(g, x, y, CELL_SIZE, CELL_SIZE);
				}

				// Draw spiders
				g.setColor(Color.RED);
				for (Spider spider : spiders) {
					spider.drawSpider(g, CELL_SIZE, offsetX, offsetY);
				}

				// Draw mines
				g.setColor(Color.DARK_GRAY);
				for (Mine mine : mines) {
					mine.drawMine(g, CELL_SIZE, offsetX, offsetY);
				}

				// Draw the thicker outside borders of the grid in black
				g.setColor(Color.BLACK);
				g.drawRect(offsetX, offsetY, CELL_SIZE * GRID_SIZE - 1, CELL_SIZE * GRID_SIZE - 1);
			}
		};

		// Create "Save" button
		JButton saveButton = new JButton("Save");
		saveButton.setPreferredSize(new Dimension(CELL_SIZE * GRID_SIZE, 20));

		// Add action listener to the "Save" button
		saveButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				// Handle "Save" button click
				saveBoardData();
			}
		});

		// Add the grid to the center of the BorderLayout
		gridPanel.add(saveButton, BorderLayout.SOUTH);

		// Add the grid panel to the content pane
		add(gridPanel);

		// Set the preferred size of the grid panel
		gridPanel.setPreferredSize(new Dimension(550, 550));

		// Use BorderLayout to center the grid
		setLayout(new BorderLayout());
		add(gridPanel, BorderLayout.CENTER);

		pack(); // Adjusts the size of the JFrame to fit its content
		setLocationRelativeTo(null); // Centers the JFrame on the screen
		setVisible(true);
	}

	private void saveBoardData() {
		try (ObjectOutputStream outputStream = new ObjectOutputStream(new FileOutputStream("boardData.ser"))) {
			// Save the board data
			outputStream.writeObject(walls);
			outputStream.writeObject(goldNuggets);
			outputStream.writeObject(emeralds);
			outputStream.writeObject(diamonds);
			outputStream.writeObject(spiders);
			outputStream.writeObject(mines);
			outputStream.writeObject(new Point(startX, startY));
	        outputStream.writeObject(new Point(exitX, exitY));
			
			
			JOptionPane.showMessageDialog(this, "Board data saved successfully");
		} catch (IOException e) {
			e.printStackTrace();
			JOptionPane.showMessageDialog(this, "Error saving board data");
		}
	}

	private void addStartAndExitPoints() {
		Random random = new Random();

		// Select a random side for the start point (top, bottom, left, or right)
		int side = random.nextInt(4);

		// Add start point
		switch (side) {
		case 0: // Top side
			startX = random.nextInt(GRID_SIZE);
			startY = 0;
			break;
		case 1: // Bottom side
			startX = random.nextInt(GRID_SIZE);
			startY = GRID_SIZE - 1;
			break;
		case 2: // Left side
			startX = 0;
			startY = random.nextInt(GRID_SIZE);
			break;
		case 3: // Right side
			startX = GRID_SIZE - 1;
			startY = random.nextInt(GRID_SIZE);
			break;
		}

		// Select a different side for the exit point
		do {
			side = random.nextInt(4);
		} while (side == (startY == 0 ? 1 : startY == GRID_SIZE - 1 ? 0 : startX == 0 ? 3 : 2));

		// Add exit point
		switch (side) {
		case 0: // Top side
			exitX = random.nextInt(GRID_SIZE);
			exitY = 0;
			break;
		case 1: // Bottom side
			exitX = random.nextInt(GRID_SIZE);
			exitY = GRID_SIZE - 1;
			break;
		case 2: // Left side
			exitX = 0;
			exitY = random.nextInt(GRID_SIZE);
			break;
		case 3: // Right side
			exitX = GRID_SIZE - 1;
			exitY = random.nextInt(GRID_SIZE);
			break;
		}

		occupiedCells.add(new Point(startX, startY));
		occupiedCells.add(new Point(exitX, exitY));
	}

	private void addRandomWalls() {
		Random random = new Random();

		for (int i = 0; i < WALL_COUNT; i++) {
			Point randomPoint = getRandomPoint(random);
			walls[randomPoint.x][randomPoint.y] = true;
			occupiedCells.add(randomPoint);
		}
	}

	private void addRandomGoldNuggets() {
		goldNuggets = new GoldNugget[GOLD_NUGGET_COUNT];
		Random random = new Random();

		for (int i = 0; i < GOLD_NUGGET_COUNT; i++) {
			Point randomPoint = getRandomPoint(random);
			goldNuggets[i] = new GoldNugget(randomPoint.x, randomPoint.y);
			occupiedCells.add(randomPoint);
		}
	}

	private void addRandomEmeralds() {
		emeralds = new Emerald[EMERALD_COUNT];
		Random random = new Random();

		for (int i = 0; i < EMERALD_COUNT; i++) {
			Point randomPoint = getRandomPoint(random);
			emeralds[i] = new Emerald(randomPoint.x, randomPoint.y);
			occupiedCells.add(randomPoint);
		}
	}

	private void addRandomDiamonds() {
		diamonds = new Diamond[DIAMOND_COUNT];
		Random random = new Random();

		for (int i = 0; i < DIAMOND_COUNT; i++) {
			Point randomPoint = getRandomPoint(random);
			diamonds[i] = new Diamond(randomPoint.x, randomPoint.y);
			occupiedCells.add(randomPoint);
		}
	}

	private void addRandomSpiders() {
		spiders = new Spider[SPIDER_COUNT];
		Random random = new Random();

		for (int i = 0; i < SPIDER_COUNT; i++) {
			Point randomPoint = getRandomPoint(random);
			spiders[i] = new Spider(randomPoint.x, randomPoint.y);
			occupiedCells.add(randomPoint);
		}
	}

	private void addRandomMines() {
		mines = new Mine[MINE_COUNT];
		Random random = new Random();

		for (int i = 0; i < MINE_COUNT; i++) {
			Point randomPoint = getRandomPoint(random);
			mines[i] = new Mine(randomPoint.x, randomPoint.y);
			occupiedCells.add(randomPoint);
		}
	}

	private Point getRandomPoint(Random random) {
		int x, y;
		do {
			x = random.nextInt(GRID_SIZE);
			y = random.nextInt(GRID_SIZE);
		} while (occupiedCells.contains(new Point(x, y)));

		return new Point(x, y);
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			new TwoDBoard();
		});
	}
}
