# 📦 Project Title

A weather application that provides detailed weather forecasts using data from Open-Meteo API combined with geocoding via Nominatim OpenStreetMap.

---

## 🧠 Table of Contents

- [About](#about)
- [Features](#features)
- [Screenshots](#screenshots)
- [Tech Stack](#tech-stack)
- [Testing](#testing)
- [Known Issues](#known-issues)
- [License](#license)
- [Contributing](#contributing)
- [Contact](#contact)

---

## 📖 About


- This application allows users to view current, hourly and daily weather forecasts for a specified location. It helps the user to stay updated on the local weather conditions like wind speed, humidity and temperature.
- The application is meant for everyone in need of weather updates.

---

## ✨ Features

- ✅ Displays current weather conditions (temperature and wind speed).
- ✅ Displays hourly weather forecast for next 7 days.
- ✅ Provides a 7 day weather forecast.
- ✅ Possibility to display weather forecast for different locations by searching different city names.
- ✅ GPS support to display forecast for current location easily.

---

## 📸 Screenshots

![Welcome Message](pictures/image(05).png)
![Welcome Message Error](pictures/image(06).png)
![Welcome message Loading](pictures/image(07).png)
![Main View](pictures/image(08).png)
![Daily View](pictures/image(09).png)

---

## 🧰 Tech Stack

- Language: Kotlin, Java
- UI Framework: Jetpack Compose
- API: Open-Meteo API, Nominatim OpenStreetMap API
- Networking: Retrofit for fetching data
- Location Services: Google Play Services Location Provider API
- Permissions & Lifecycle: Androidx Lifecycle + Compose integration

---

## 🧪 Testing

- Internet connection is required since the app fetches weather data from the Open-Meteo API.
- You can test the app by running it on an emulator in Android Studio or a physical Android device.

---

## 🐞 Known Issues

- API Response Delay: Depending on the network speed the API responses may be slow.
- The App requires restart if the GPS permission is not granted at the start.

---

## 📜 License

```
MIT License. See LICENSE file for details.
```

---

## 🤝 Contributing

Pull requests are welcome. For major changes, open an issue first to discuss.

---

## 📫 Contact

Project maintained by [Jonna Nyrhinen](mailto:jonnu.nyrhinen@gmail.com).
