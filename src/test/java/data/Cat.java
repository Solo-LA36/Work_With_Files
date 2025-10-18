package data;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

public class Cat {
    private String name;
    private int age;
    private String breed;
    private String color;
    private double weight;
    private List<String> temperament;

    @JsonProperty("favorite_food")
    private List<String> favoriteFood;

    private Map<String, Object> features;

    @JsonProperty("daily_routine")
    private Map<String, String> dailyRoutine;

    private Map<String, Object> health;


    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public String getBreed() { return breed; }
    public void setBreed(String breed) { this.breed = breed; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public double getWeight() { return weight; }
    public void setWeight(double weight) { this.weight = weight; }

    public List<String> getTemperament() { return temperament; }
    public void setTemperament(List<String> temperament) { this.temperament = temperament; }

    public List<String> getFavoriteFood() { return favoriteFood; }
    public void setFavoriteFood(List<String> favoriteFood) { this.favoriteFood = favoriteFood; }

    public Map<String, Object> getFeatures() { return features; }
    public void setFeatures(Map<String, Object> features) { this.features = features; }

    public Map<String, String> getDailyRoutine() { return dailyRoutine; }
    public void setDailyRoutine(Map<String, String> dailyRoutine) { this.dailyRoutine = dailyRoutine; }

    public Map<String, Object> getHealth() { return health; }
    public void setHealth(Map<String, Object> health) { this.health = health; }
}