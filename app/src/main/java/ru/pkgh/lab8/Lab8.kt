package ru.pkgh.lab6

// Перечисление возможных статусов авиарейса и правил перехода между ними
enum class FlightStatus(val title: String) {
    SCHEDULED("Запланирован"),
    CHECK_IN("Регистрация"),
    BOARDING("Посадка"),
    IN_FLIGHT("В полёте"),
    ARRIVED("Прибыл"),
    CANCELLED("Отменён");

    // Проверяем, разрешён ли переход в следующее состояние (строго без ветки else)
    fun canMoveTo(next: FlightStatus): Boolean = when (this) {
        SCHEDULED -> next == CHECK_IN || next == CANCELLED
        CHECK_IN -> next == BOARDING || next == CANCELLED
        BOARDING -> next == IN_FLIGHT || next == CANCELLED
        IN_FLIGHT -> next == ARRIVED
        ARRIVED, CANCELLED -> false
    }
}

// Перечисление-справочник классов обслуживания с коэффициентом стоимости билета
enum class ServiceClass(val title: String, val priceMultiplier: Double) {
    ECONOMY("Эконом", 1.0),
    BUSINESS("Бизнес", 2.5),
    FIRST("Первый класс", 4.0)
}

// Data-класс, описывающий конкретный авиарейс (все свойства val)
data class Flight(
    val flightNumber: String,
    val destination: String,
    val basePrice: Double,
    val serviceClass: ServiceClass,
    val status: FlightStatus = FlightStatus.SCHEDULED // Статус по умолчанию
) {
    // Проверка корректности данных при создании объекта
    init {
        if (basePrice <= 0) {
            throw IllegalArgumentException("Базовая стоимость билета должна быть больше нуля: $basePrice")
        }
    }

    // Расчёт итоговой стоимости билета с учётом коэффициента класса обслуживания
    fun totalTicketPrice(): Double = basePrice * serviceClass.priceMultiplier

    // Перевод рейса в новый статус через copy (возвращает null, если переход запрещён)
    fun moveTo(next: FlightStatus): Flight? {
        if (!status.canMoveTo(next)) return null
        return copy(status = next)
    }
}

// Функция подсчёта количества рейсов в каждом из статусов (перебором entries)
fun printFlightsReport(flights: List<Flight>) {
    println("\n--- Сводка по статусам рейсов ---")
    for (st in FlightStatus.values()) {
        val count = flights.count { it.status == st }
        println("${st.title}: $count")
    }
}

fun main() {
    println("=== 1. Создание и вывод объектов ===")
    var f1 = Flight("SU-102", "Москва", 5000.0, ServiceClass.ECONOMY)
    val f2 = Flight("SU-102", "Москва", 5000.0, ServiceClass.ECONOMY)
    val f3 = Flight("DP-405", "Сочи", 8000.0, ServiceClass.BUSINESS, FlightStatus.BOARDING)
    val f4 = Flight("S7-812", "Казань", 6000.0, ServiceClass.FIRST, FlightStatus.ARRIVED)

    println(f1)
    println(f3)
    println("Цена билета на рейс ${f3.flightNumber} (${f3.serviceClass.title}): ${f3.totalTicketPrice()} руб.")

    println("\n=== 2. Сравнение двух объектов через == ===")
    println("f1 == f2 (одинаковые данные): ${f1 == f2}") // Вернёт true
    println("f1 == f3 (разные данные): ${f1 == f3}")     // Вернёт false

    println("\n=== 3. Изменение через copy ===")
    val upgradedFlight = f1.copy(serviceClass = ServiceClass.BUSINESS)
    println("Оригинал: $f1")
    println("Копия (повышен класс): $upgradedFlight (новая цена: ${upgradedFlight.totalTicketPrice()} руб.)")

    println("\n=== 4. Проверка переходов между состояниями ===")
    // Запрещённый переход (из "Запланирован" сразу в "Прибыл")
    val badTransition = f1.moveTo(FlightStatus.ARRIVED)
    if (badTransition == null) {
        println("Ошибка перехода: нельзя перевести рейс из '${f1.status.title}' сразу в '${FlightStatus.ARRIVED.title}'")
    }

    // Разрешённый переход (из "Запланирован" в "Регистрация")
    val goodTransition = f1.moveTo(FlightStatus.CHECK_IN)
    if (goodTransition != null) {
        f1 = goodTransition
        println("Успешный переход: новый статус рейса ${f1.flightNumber} — '${f1.status.title}'")
    }

    // Формируем список всех рейсов и выводим статистику
    val allFlights = listOf(f1, upgradedFlight, f3, f4)
    printFlightsReport(allFlights)
}
