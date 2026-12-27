# Just Smash

A cashier program (point of sale) for a burger restaurant called Just Smash. It is a desktop program written in Java with Swing and [FlatLaf](https://www.formdev.com/flatlaf/).

![The cashier's window](docs/screenshots/dashboard.png)

## Demo video



https://github.com/user-attachments/assets/257a8199-a7c3-4778-b33e-c8fbb64d3e0a


[Watch the demo](docs/demo.mp4)

## Features

- **Menu:** 15 items with a picture, a price and a quantity from 0 to 20
- **Order:** the tax (14%), subtotal and total follow every change
- **Receipt:** shows the items while you choose them, adds the totals, and prints
- **Login:** only a hash of the password is saved, and 5 wrong passwords need a wait
- **Clock:** the time and date, updated every second
- **Window:** move it, minimize it or make it any size. The menu arranges itself

## Screenshots

| Login | A small window |
|---|---|
| ![The login window with the demo account](docs/screenshots/login.png) | ![The menu in three columns](docs/screenshots/small.png) |

## How to run

You need [Java 17 or newer](https://adoptium.net/) (the JDK). The first run downloads Maven for you.

On Windows:

```powershell
.\mvnw.cmd package
java -jar target\just-smash.jar
```

On Linux or macOS:

```bash
./mvnw package
java -jar target/just-smash.jar
```

The first command also runs the tests.

## Login

| Username | Password |
|---|---|
| `cashier` | `smash123` |

This is a demo account that everyone can see. To use your own, delete `data/account.properties` if it is there, then start the program like this and choose a username and password:

```
java -jar target/just-smash.jar --own-account
```

## How to use it

1. Choose a quantity, then tick **Purchase**.
2. Press **Total** to add the totals to the receipt.
3. Press **Receipt** to print it.
4. Press **Reset** to start the next order.

## How it works

It was our project for the object-oriented programming (OOP) course. The rules of the shop know nothing about the windows, so they can be tested alone.

```mermaid
classDiagram
    class Menu {
        <<interface>>
    }
    class Account {
        <<interface>>
    }
    class TaxRule {
        <<interface>>
    }
    class OrderListener {
        <<interface>>
    }
    class Receipt {
        <<abstract>>
    }
    Menu <|.. BurgerMenu
    Account <|.. FileAccount
    Account <|.. ProtectedAccount
    ProtectedAccount --> Account : protects
    TaxRule <|.. PercentTax
    Receipt <|-- DraftReceipt
    Receipt <|-- FinalReceipt
    CashRegister *-- Order
    Order --> TaxRule
    CashRegister ..> Receipt : writes
    CashRegister --> OrderListener : tells
    OrderListener <|.. OrderPanel
    OrderListener <|.. ProductCard
```

| Package | Its job |
|---|---|
| `menu` | The products and their prices |
| `order` | The quantities, tax, totals and receipt |
| `account` | The login, the password hash and the wait after 5 wrong passwords |
| `ui` | The windows |

### OOP

| Idea | Where |
|---|---|
| Encapsulation | `Order` keeps its quantities private and refuses a wrong one |
| Abstraction | `Menu`, `Account`, `TaxRule` and `OrderListener` say what is needed, not how it is done |
| Inheritance | `DraftReceipt` and `FinalReceipt` extend `Receipt` |
| Polymorphism | `CashRegister` writes any `Receipt`, and each one ends in its own way |

### SOLID

| Principle | Where |
|---|---|
| Single responsibility | `PasswordHasher` only hashes, `FileAccount` only saves, `LoginLimit` only counts |
| Open/closed | A new tax is a new `TaxRule`. `Order` does not change |
| Liskov substitution | `ProtectedAccount` works anywhere an `Account` is needed |
| Interface segregation | The interfaces are small. A listener writes only the methods it needs |
| Dependency inversion | The windows receive a `Menu`, an `Account` and a `CashRegister`. `Main` connects them |

### Design patterns

| Pattern | Where |
|---|---|
| Observer | The cards and the order panel follow `CashRegister` |
| Strategy | `TaxRule` |
| Template method | `Receipt.write` |
| Proxy | `ProtectedAccount` stands in front of `FileAccount` |

## Limits

- One account. Admin and Cashier open the same dashboard
- Orders are not saved after you close the program

## Team

- Mohamed Ahmed
- Abdelaziz
- Omar Nader

## License

[MIT](LICENSE), by the three of us.
