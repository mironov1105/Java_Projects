package JSON;

import com.fasterxml.jackson.annotation.*;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.LinkedList;
import java.util.List;

public class JSONWorker {
    //@JsonAutoDetect
    @JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property="type")
    @JsonSubTypes({ @JsonSubTypes.Type(value=Cat.class, name="cat")})
    static class Cat{
        @JsonProperty("alias")// меняет 'name' на alias
        public String name;
        public int age;
        @JsonIgnore//пропускает weight
        public int weight;
    }

    public static void main(String[] args) throws IOException {
        Cat cat = new Cat();
        cat.name = "Basia";
        cat.age = 7;
        cat.weight = 5;

        StringWriter writer = new StringWriter();//храниение json представления обьекта.

        ObjectMapper mapper = new ObjectMapper();//объект, выполняющий сериализацию.

        mapper.writeValue(writer, cat);//пишем json представление в writer.

        String result = writer.toString();
        System.out.println(result);

        result = "{ \"name\":\"Basia\", \"age\":5, \"weight\":4}";

        StringReader reader = new StringReader(result);//хранилище json до десериализации.

        Cat catJ = mapper.readValue(reader, Cat.class);//десериализация в объект catJ.

        System.out.println(catJ.name + " " + catJ.age + " " + catJ.weight);
    }
}
