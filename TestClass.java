// Это тестовый класс для демонстрации обфускации
public class TestClass {
    // Поля класса
    private String userName;
    private int userAge;
    private double userSalary;
    private boolean isActive;

    // Конструктор класса
    public TestClass(String name, int age, double salary) {
        this.userName = name;
        this.userAge = age;
        this.userSalary = salary;
        this.isActive = true;

        // Вызов метода инициализации
        initializeUser();
    }

    // Метод инициализации
    private void initializeUser() {
        System.out.println("Пользователь создан: " + userName);
        printUserDetails();
    }

    // Метод для вывода деталей
    public void printUserDetails() {
        System.out.println("Имя: " + userName);
        System.out.println("Возраст: " + userAge);
        System.out.println("Зарплата: " + userSalary);
        System.out.println("Активен: " + isActive);
    }

    // Геттеры и сеттеры
    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public int getUserAge() {
        return userAge;
    }

    public void setUserAge(int userAge) {
        if (userAge > 0) {
            this.userAge = userAge;
        }
    }

    public double getUserSalary() {
        return userSalary;
    }

    public void setUserSalary(double userSalary) {
        if (userSalary >= 0) {
            this.userSalary = userSalary;
        }
    }

    // Метод с вычислениями
    public double calculateAnnualSalary() {
        double annualSalary = userSalary * 12;
        double bonus = annualSalary * 0.1; // 10% бонус
        return annualSalary + bonus;
    }

    // Метод с условиями
    public void checkUserStatus() {
        if (userAge >= 18 && userSalary > 0) {
            System.out.println("Пользователь совершеннолетний и работает");
        } else {
            System.out.println("Пользователь не соответствует критериям");
        }
    }

    /*
     * Главный метод для тестирования
     * Этот метод создает объект и тестирует функциональность
     */
    public static void main(String[] args) {
        // Создаем тестовый объект
        TestClass testUser = new TestClass("Иван Иванов", 25, 50000.0);

        // Тестируем методы
        testUser.printUserDetails();

        double annual = testUser.calculateAnnualSalary();
        System.out.println("Годовая зарплата с бонусом: " + annual);

        testUser.checkUserStatus();

        // Меняем значения
        testUser.setUserAge(30);
        testUser.setUserSalary(60000.0);

        // Проверяем изменения
        testUser.printUserDetails();
    }
}