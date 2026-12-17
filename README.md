# # 💱 CurrencyRatesApp

**An Android application for retrieving, displaying, and filtering currency exchange rates.**

## 📌 Project Overview

CurrencyRatesApp is an Android application developed as part of the Mobile Application Development Technologies (MADT) Lab #6 assignment at Vilnius University.

The application retrieves currency exchange rates from the FloatRates XML API, processes the data in the background, and displays exchange rates in a simple and user-friendly interface.

## ✨ Features

- **Live Currency Rates:** Retrieves exchange rates from the FloatRates API.
- **XML Data Parsing:** Extracts currency codes, names, and exchange rates from XML responses.
- **Background Processing:** Downloads data without blocking the main UI thread.
- **Currency Search:** Search for currencies using their code or name.
- **Currency Filtering:** Displays matching currencies based on user input.
- **Refresh Functionality:** Reloads the latest available exchange rates.
- **Error Handling:** Displays an error message when network requests or XML parsing fail.
- **Loading Indicator:** Provides feedback while currency data is loading.

## 🛠️ Technologies Used

| Technology | Purpose |
|---|---|
| Java | Android application development |
| XML | User interface design and API data format |
| Android Studio | Development environment |
| FloatRates API | Currency exchange rate data |
| ListView | Displaying currency rates |
| ExecutorService | Background processing |
| SAX Parser | XML data parsing |

## 🌐 API Integration

The application uses the FloatRates USD exchange rate feed:

```http
https://www.floatrates.com/daily/usd.xml
```

The application extracts the following XML fields:

- `targetCurrency` – Currency code.
- `targetName` – Currency name.
- `exchangeRate` – Exchange rate relative to USD.

## 📂 Project Structure

```text
CurrencyRatesApp/
│
├── app/
│   └── src/
│       ├── main/
│       │   ├── java/
│       │   │   └── com/example/currencyratesapp/
│       │   │       ├── MainActivity.java
│       │   │       ├── DataLoader.java
│       │   │       ├── Parser.java
│       │   │       └── CurrencyRate.java
│       │   │
│       │   ├── res/
│       │   │   └── layout/
│       │   │       └── activity_main.xml
│       │   │
│       │   └── AndroidManifest.xml
│       │
│       └── test/
│
├── README.md
└── build.gradle.kts
```

## 🚀 Getting Started

1. Clone the repository:

```bash
git clone https://github.com/Shanto131/CurrencyRatesApp.git
```

2. Open the project in Android Studio.
3. Allow Gradle synchronization to finish.
4. Connect an Android device or start an emulator.
5. Run the application.

An active internet connection is required to retrieve currency rates.

## 🧪 Testing

The application includes unit tests for:

- XML data parsing.
- Currency code and name extraction.
- Invalid exchange rate handling.
- Empty or invalid API responses.
- Currency formatting.
- Currency filtering.

## 🎓 Academic Information

- **University:** Vilnius University
- **Course:** Mobile Application Development Technologies (MADT)
- **Assignment:** Lab #6 – XML/JSON Data Parsing from the Web API
- **Project:** CurrencyRatesApp

## 👨‍💻 Author

Developed as an academic project for Vilnius University.

## 📄 License

This project was created for educational purposes.
