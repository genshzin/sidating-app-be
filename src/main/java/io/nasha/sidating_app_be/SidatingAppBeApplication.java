package io.nasha.sidating_app_be;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.boot.CommandLineRunner;

import io.nasha.sidating_app_be.service.UserProfileService;
import io.nasha.sidating_app_be.service.PostService;
import io.nasha.sidating_app_be.dto.user.CreateUserDto;
import io.nasha.sidating_app_be.dto.post.CreatePostDto;
import java.time.ZoneId;
import com.github.javafaker.Faker;
import com.github.javafaker.Name;

import java.util.Locale;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@SpringBootApplication
@EnableJpaAuditing
public class SidatingAppBeApplication {

	public static void main(String[] args) {
		SpringApplication.run(SidatingAppBeApplication.class, args);
	}

	// @Bean
	// public CommandLineRunner createDummyData(UserProfileService userProfileService, PostService postService) {
	// 	return args -> {
	// 		System.out.println("Generating dummy user profiles...");
	// 		Faker faker = new Faker(Locale.of("id_ID"));
	// 		List<UUID> userIds = new ArrayList<>();

	// 		// Generate 100 UserProfiles
	// 		for (int i = 0; i < 100; i++) {
	// 			Name name = faker.name();
	// 			CreateUserDto createUserDto = CreateUserDto.builder()
	// 					.name(name.fullName())
	// 					.nickname(name.firstName())
	// 					.email(name.username() + "@apap.id")
	// 					.phoneNumber(faker.phoneNumber().phoneNumber())
	// 					.location(faker.address().fullAddress())
	// 					.bio(faker.witcher().quote())
	// 					.hobbies(faker.book().genre())
	// 					.interests(faker.witcher().school())
	// 					.gender(i % 2 == 0 ? "MALE" : "FEMALE")
	// 					.birthdate(faker.date().birthday(20, 25).toInstant().atZone(ZoneId.systemDefault()).toLocalDate())
	// 					.build();

	// 			var user = userProfileService.createUserProfile(createUserDto);
	// 			userIds.add(user.getId());
	// 		}

	// 		System.out.println("Generating dummy posts...");
	// 		for (int i = 0; i < 100; i++) {
	// 			UUID userId = userIds.get(faker.number().numberBetween(0, userIds.size()));
	// 			CreatePostDto createPostDto = CreatePostDto.builder()
	// 					.userProfileId(userId)
	// 					.imageUrl(faker.internet().avatar())
	// 					.caption(faker.lorem().sentence())
	// 					.build();
	// 			postService.createPost(createPostDto);
	// 		}

	// 		System.out.println("Dummy data generation complete.");
	// 	};
	// }
		
}
