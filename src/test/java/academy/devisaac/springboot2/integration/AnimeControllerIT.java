package academy.devisaac.springboot2.integration;

import academy.devisaac.springboot2.domain.Anime;
import academy.devisaac.springboot2.repository.AnimeRepository;
import academy.devisaac.springboot2.rquests.AnimePostRequestBody;
import academy.devisaac.springboot2.util.AnimeCreator;
import academy.devisaac.springboot2.util.AnimePostRequestBodyCreator;
import academy.devisaac.springboot2.wrapper.PageableResponse;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.annotation.DirtiesContext;

import java.util.List;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class AnimeControllerIT {

    @Autowired
    private TestRestTemplate testRestTemplate;
    @LocalServerPort
    private int port;

    @Autowired
    private AnimeRepository animeRepository;


    @Test
    @DisplayName("list returns list of anime inside page object when successful")
    void list_ReturnsListOfAnimesInsidePageObject_WhenSuccessful() {
        Anime savedAnime = animeRepository.save(AnimeCreator.createAnimeTobeSaved());

        String expectedName = savedAnime.getName();

        PageableResponse<Anime> animePage = testRestTemplate.exchange("/animes", HttpMethod.GET, null,
                new ParameterizedTypeReference<PageableResponse<Anime>>() {
                }).getBody();

        Assertions.assertThat(animePage).isNotNull();

        Assertions.assertThat(animePage.toList())
                .isNotEmpty()
                .hasSize(1);

        Assertions.assertThat(animePage.toList().getFirst().getName()).isEqualTo(expectedName);
    }


    @Test
    @DisplayName("list returns of anime inside page object when successful")
    void list_returnsListOfAnimesInsidePageObject_WhenSuccessful(){
        Anime savedAnime = animeRepository.save(AnimeCreator.createAnimeTobeSaved());

        String expectedName = savedAnime.getName();

        List<Anime> animes = testRestTemplate.exchange("/animes/all", HttpMethod.GET, null,
                new ParameterizedTypeReference<List<Anime>>() {
                }).getBody();

        Assertions.assertThat(animes)
                .isNotNull()
                .isNotEmpty()
                .hasSize(1);


        Assertions.assertThat(animes.getFirst().getName()).isEqualTo(expectedName);


    }


   @Test
   @DisplayName("list returns of anime inside page object when successful")
   void listAll_returnsListOfAnimes_WhenSuccessful(){
       Anime savedAnime = animeRepository.save(AnimeCreator.createAnimeTobeSaved());

       String expectedName = savedAnime.getName();

       List<Anime> animes = testRestTemplate.exchange("/animes/all", HttpMethod.GET, null,
               new ParameterizedTypeReference<List<Anime>>() {
               }).getBody();

       Assertions.assertThat(animes)
               .isNotNull()
               .isNotEmpty()
               .hasSize(1);


       Assertions.assertThat(animes.getFirst().getName()).isEqualTo(expectedName);
   }


    @Test
    @DisplayName("findById returns  anime when successful")
    void findById_returnsListOfAnimes_WhenSuccessful(){
        Anime savedAnime = animeRepository.save(AnimeCreator.createAnimeTobeSaved());

        Long expecetedId = savedAnime.getId();

        Anime anime = testRestTemplate.getForObject("/animes/{id}", Anime.class, expecetedId);

        Assertions.assertThat(anime).isNotNull();

        Assertions.assertThat(anime.getId()).isNotNull().isEqualTo(expecetedId);
    }


   @Test
   @DisplayName("findByName returns list of anime when successful")
   void findByName_returnsListOfAnimes_WhenSuccessful(){
       Anime savedAnime = animeRepository.save(AnimeCreator.createAnimeTobeSaved());

       String expectedName = savedAnime.getName();
       String url = String.format("/animes/find/%s", expectedName);
       List<Anime> animes = testRestTemplate.exchange(url, HttpMethod.GET, null,
               new ParameterizedTypeReference<List<Anime>>() {
               }).getBody();

       Assertions.assertThat(animes)
               .isNotNull()
               .isNotEmpty()
               .hasSize(1);


       Assertions.assertThat(animes.getFirst().getName()).isEqualTo(expectedName);
   }



    @Test
    @DisplayName("findByName returns list empty list of anime when anime is not found")
    void findByName_returnsListOfAnimes_WhenAnimeIsNotFound(){
        List<Anime> animes = testRestTemplate.exchange("/animes/find/%s", HttpMethod.GET, null,
                new ParameterizedTypeReference<List<Anime>>() {
                }).getBody();

        Assertions.assertThat(animes)
                .isNotNull()
                .isEmpty();
    }


   @Test
   @DisplayName("save returns anime when successful")
   void save_returnsAnimes_WhenSuccessful(){
        AnimePostRequestBody animePostRequestBody = AnimePostRequestBodyCreator.createAnimePostRequestBody();
       ResponseEntity<Anime> animeResponseEntity = testRestTemplate.postForEntity("/animes", animePostRequestBody, Anime.class);

       Assertions.assertThat(animeResponseEntity).isNotNull();
       Assertions.assertThat(animeResponseEntity.getStatusCode()).isEqualTo(HttpStatus.CREATED);
       Assertions.assertThat(animeResponseEntity.getBody().getId()).isNotNull();

   }

  @Test
  @DisplayName("replace update anime when successful")
  void replace_returnsAnime_WhenSuccessful(){
      Anime savedAnime = animeRepository.save(AnimeCreator.createAnimeTobeSaved());

        savedAnime.setName("new name");

      ResponseEntity<Void> animeResponseEntity = testRestTemplate.exchange("/animes", HttpMethod.PUT, new HttpEntity<>(savedAnime), Void.class);

      Assertions.assertThat(animeResponseEntity).isNotNull();
      Assertions.assertThat(animeResponseEntity.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

  }

    @Test
    @DisplayName("delete removes anime when successful")
    void delete_RemovesAnime_WhenSuccessful(){

        Anime savedAnime = animeRepository.save(AnimeCreator.createAnimeTobeSaved());

        savedAnime.setName("new name");

        ResponseEntity<Void> animeResponseEntity = testRestTemplate.exchange("/animes/{id}", HttpMethod.DELETE, null, Void.class, savedAnime.getId());

        Assertions.assertThat(animeResponseEntity).isNotNull();
        Assertions.assertThat(animeResponseEntity.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);


    }

}