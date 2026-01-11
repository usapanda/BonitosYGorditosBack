package ebs.isabella.config;

import ebs.isabella.model.Product;
import ebs.isabella.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.List;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner initDatabase(ProductRepository repository) {
        return args -> {
            if (repository.count() == 0) {

                String imageUrl = "https://images.unsplash.com/photo-1690985210992-3a5f9e1aaaaf?w=400&h=400&fit=crop";

                List<Product> products = List.of(
                    new Product("Dog Food - Beef Flavor", "Nutritious beef-flavored dog food", new BigDecimal("25.99"), 50, imageUrl),
                    new Product("Cat Food - Salmon Delight", "Premium salmon cat food", new BigDecimal("22.49"), 40, imageUrl),
                    new Product("Bird Seed Mix", "Healthy seed mix for all birds", new BigDecimal("15.99"), 30, imageUrl),
                    new Product("Dog Chew Toy", "Durable chew toy for dogs", new BigDecimal("12.99"), 60, imageUrl),
                    new Product("Cat Scratching Post", "Keep your cat entertained and claws healthy", new BigDecimal("34.99"), 20, imageUrl),
                    new Product("Aquarium Decorations", "Decorative pieces for your fish tank", new BigDecimal("18.99"), 25, imageUrl),
                    new Product("Hamster Wheel", "Exercise wheel for hamsters", new BigDecimal("14.49"), 35, imageUrl),
                    new Product("Pet Shampoo", "Gentle shampoo for dogs and cats", new BigDecimal("9.99"), 45, imageUrl),
                    new Product("Dog Collar", "Adjustable and comfortable dog collar", new BigDecimal("11.99"), 55, imageUrl),
                    new Product("Cat Collar with Bell", "Stylish collar with safety bell", new BigDecimal("10.49"), 50, imageUrl),
                    new Product("Pet Bed - Small", "Soft and cozy bed for small pets", new BigDecimal("29.99"), 20, imageUrl),
                    new Product("Pet Bed - Large", "Spacious bed for large pets", new BigDecimal("49.99"), 15, imageUrl),
                    new Product("Dog Leash", "Durable leash for daily walks", new BigDecimal("16.99"), 40, imageUrl),
                    new Product("Catnip Toys", "Fun catnip toys for playful cats", new BigDecimal("8.99"), 70, imageUrl),
                    new Product("Bird Cage", "Spacious cage for small birds", new BigDecimal("59.99"), 10, imageUrl),
                    new Product("Hamster Cage", "Comfortable cage for hamsters", new BigDecimal("39.99"), 12, imageUrl),
                    new Product("Pet Water Fountain", "Automatic water fountain for pets", new BigDecimal("44.99"), 18, imageUrl),
                    new Product("Dog Treats", "Tasty and healthy treats for dogs", new BigDecimal("13.99"), 60, imageUrl),
                    new Product("Cat Treats", "Delicious treats for cats", new BigDecimal("12.49"), 55, imageUrl),
                    new Product("Pet Carrier", "Safe and convenient pet carrier", new BigDecimal("49.99"), 22, imageUrl)
                );

                products.forEach(repository::save);

                System.out.println("Data seeding complete: 20 pet products created.");
            } else {
                System.out.println("Database already contains data, skipping seeding.");
            }
        };
    }
}

