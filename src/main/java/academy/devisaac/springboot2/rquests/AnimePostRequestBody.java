package academy.devisaac.springboot2.rquests;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.URL;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AnimePostRequestBody {
   @NotEmpty(message = "The anime cannot be empty")
   private String name;

   @URL(message = "The URL is not valid")
   private String url;

}
