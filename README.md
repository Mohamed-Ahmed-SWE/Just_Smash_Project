# Just Smash

A cashier program (point of sale) for a burger restaurant called Just Smash. It is a desktop program written in Java with Swing and [FlatLaf](https://www.formdev.com/flatlaf/).

![The cashier's window](docs/screenshots/dashboard.png)

## Demo video

<!-- PUT THE VIDEO LINK HERE -->
[Watch the demo](docs/demo.mp4)

## Features

- **Menu:** 15 items with a picture, a price and a quantity from 0 to 20
- **Order:** the tax (14%), subtotal and total follow every change
- **Receipt:** shows the items while you choose them, adds the totals, and prints
- **Login:** you choose the username and password the first time. Only a hash of the password is saved, and 5 wrong passwords need a wait
- **Clock:** the time and date, updated every second
- **Window:** move it, minimize it or make it any size. The menu arranges itself

## Screenshots

| Login | A small window |
|---|---|
| ![Choosing a username and password](docs/screenshots/login.png) | ![The menu in three columns](docs/screenshots/small.png) |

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

The first command also runs the tests. If you forget the password, delete `data/account.properties` and choose a new one.

## How to use it

1. Choose a quantity, then tick **Purchase**.
2. Press **Total** to add the totals to the receipt.
3. Press **Receipt** to print it.
4. Press **Reset** to start the next order.

## How it works

```mermaid
flowchart LR
    Login[LoginWindow] --> Account --> File[(account.properties)]
    Login --> Dashboard[DashboardWindow]
    Dashboard --> Card[ProductCard] --> Menu
    Dashboard --> Panel[OrderPanel] --> Order
    Panel --> Receipt --> Order
```

| File | Its job |
|---|---|
| `Menu.java` | The items and their prices |
| `Order.java` | The quantities, tax and totals |
| `Receipt.java` | The text of the receipt |
| `Account.java` | The username and the password hash |
| `LoginLimit.java` | The wait after 5 wrong passwords |
| `ui/` | The windows |

## Limits

- One account. Admin and Cashier open the same dashboard
- Orders are not saved after you close the program

## License

[MIT](LICENSE)
