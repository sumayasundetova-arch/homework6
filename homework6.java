import java.util.*;

interface IPaymentStrategy {
    void pay(double amount);
}

class CreditCardPayment implements IPaymentStrategy {
    public void pay(double amount) {
        System.out.println("Оплачено " + amount + " с использованием банковской карты.");
    }
}

class PayPalPayment implements IPaymentStrategy {
    public void pay(double amount) {
        System.out.println("Оплачено " + amount + " через PayPal.");
    }
}

class CryptoPayment implements IPaymentStrategy {
    public void pay(double amount) {
        System.out.println("Оплачено " + amount + " с использованием криптовалюты.");
    }
}

class PaymentContext {
    private IPaymentStrategy strategy;

    public void setPaymentStrategy(IPaymentStrategy strategy) {
        this.strategy = strategy;
    }

    public void executePayment(double amount) {
        strategy.pay(amount);
    }
}

interface IObserver {
    void update(String baseCurrency, String targetCurrency, double rate);
}

interface ISubject {
    void registerObserver(IObserver observer);
    void removeObserver(IObserver observer);
    void notifyObservers();
}

class CurrencyExchange implements ISubject {
    private List<IObserver> observers = new ArrayList<>();
    private String baseCurrency = "KZT";
    private Map<String, Double> rates = new HashMap<>();

    public void setRate(String targetCurrency, double rate) {
        rates.put(targetCurrency, rate);
        notifyObservers();
    }

    public void registerObserver(IObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(IObserver observer) {
        observers.remove(observer);
    }

    public void notifyObservers() {
        for (IObserver observer : observers) {
            for (Map.Entry<String, Double> entry : rates.entrySet()) {
                observer.update(baseCurrency, entry.getKey(), entry.getValue());
            }
        }
    }
}

class EmailNotifier implements IObserver {
    public void update(String base, String target, double rate) {
        System.out.println("[EMAIL] Курс: 1 " + target + " = " + rate + " " + base);
    }
}

class SMSService implements IObserver {
    public void update(String base, String target, double rate) {
        System.out.println("[SMS] Обновление курса: " + target + "/" + base + " = " + rate);
    }
}

class Logger implements IObserver {
    public void update(String base, String target, double rate) {
        System.out.println("[LOG] Зафиксировано изменение курса: 1 " + target + " = " + rate + " " + base);
    }
}

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // паттерна Стратегия
        System.out.println("Демонстрация паттерна 'Стратегия'");
        System.out.println("Выберите способ оплаты (1: Банковская карта, 2: PayPal, 3: Криптовалюта): ");
        int choice = scanner.nextInt();
        System.out.println("Введите сумму для оплаты: ");
        double amount = scanner.nextDouble();

        PaymentContext context = new PaymentContext();
        switch (choice) {
            case 1:
                context.setPaymentStrategy(new CreditCardPayment());
                break;
            case 2:
                context.setPaymentStrategy(new PayPalPayment());
                break;
            case 3:
                context.setPaymentStrategy(new CryptoPayment());
                break;
            default:
                System.out.println("Неверный выбор. Оплата отменена.");
                break;
        }
        if (choice >= 1 && choice <= 3) {
            context.executePayment(amount);
        }

        System.out.println();

        // паттерн Наблюдатель
        System.out.println("Демонстрация паттерна 'Наблюдатель'");
        CurrencyExchange exchange = new CurrencyExchange();

        IObserver email = new EmailNotifier();
        IObserver sms = new SMSService();
        IObserver log = new Logger();

        exchange.registerObserver(email);
        exchange.registerObserver(sms);
        exchange.registerObserver(log);

        System.out.println("Установка курса: 1 USD = 470 KZT");
        exchange.setRate("USD", 540.0);
        System.out.println();

        System.out.println("Удаление SMS-наблюдателя и установка курса: 1 EUR = 510 KZT");
        exchange.removeObserver(sms);
        exchange.setRate("EUR", 630.0);

        scanner.close();
    }
}