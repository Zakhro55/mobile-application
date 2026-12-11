package exercise132

interface Shape {
    fun area(): Double
    fun describe(): String = "This shape has an area of ${area()}"
}

class Circle(val radius: Double) : Shape {
    override fun area(): Double = Math.PI * radius * radius
}

class Rectangle(val width: Double, val height: Double) : Shape {
    override fun area(): Double = width * height
}
// An interface cannot have a constructor or store its own state.
// A class can implement several interfaces.


fun main() {
    println(Circle(2.0).describe())
    println(Rectangle(3.0, 4.0).describe())
}