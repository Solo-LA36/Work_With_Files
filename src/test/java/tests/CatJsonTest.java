package tests;

import com.fasterxml.jackson.databind.ObjectMapper;
import data.Cat;
import data.CatData;
import org.junit.jupiter.api.Test;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CatJsonTest {

    @Test
    void testCatJsonParsing() throws Exception {
        ObjectMapper objectMapper = new ObjectMapper();
        InputStream inputStream = getClass().getClassLoader().getResourceAsStream("cat.json");

        CatData catData = objectMapper.readValue(inputStream, CatData.class);
        Cat cat = catData.getCat();


        assertEquals("Whiskers", cat.getName());
        assertEquals(3, cat.getAge());
        assertEquals("British Shorthair", cat.getBreed());
        assertEquals("grey marble", cat.getColor());
        assertEquals(5.2, cat.getWeight(), 0.01);


        assertIterableEquals(
                List.of("playful", "independent", "affectionate"),
                cat.getTemperament()
        );


        assertIterableEquals(
                List.of("salmon", "cottage cheese", "premium cat food"),
                cat.getFavoriteFood()
        );


        Map<String, Object> features = cat.getFeatures();
        assertEquals("amber", features.get("eye_color"));
        assertEquals(true, features.get("has_tail"));
        assertEquals(false, features.get("neutered"));


        Map<String, String> dailyRoutine = cat.getDailyRoutine();
        assertEquals("breakfast and playing with ball", dailyRoutine.get("morning"));
        assertEquals("sleeping on the windowsill", dailyRoutine.get("afternoon"));
        assertEquals("active games and dinner", dailyRoutine.get("evening"));


        Map<String, Object> health = cat.getHealth();
        assertEquals(true, health.get("vaccinated"));
        assertEquals("none", health.get("chronic_diseases"));
    }
}
