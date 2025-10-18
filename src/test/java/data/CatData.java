package data;


import com.fasterxml.jackson.annotation.JsonProperty;

public class CatData {
    @JsonProperty("cat")
    private Cat cat;

    public Cat getCat() {
        return cat;
    }

    public void setCat(Cat cat) {
        this.cat = cat;
    }
}

