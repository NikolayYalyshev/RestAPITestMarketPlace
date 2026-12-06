package api.providers;

import org.junit.jupiter.params.provider.Arguments;

import java.util.stream.Stream;

public class AddressProvider {

    public static Stream<Arguments> providerUserAddress() {
        return Stream.of(Arguments.of("36722e9e-f25c-47d4-be5c-05ddb5054961",
                "f9ffca35-7928-45b0-b878-2da5fef64fc8",
                "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJlbWFpbCI6IkJhekxheXRlckB5YW5kZXguY29tIiwicm9sZSI6InVzZXIiLCJzdWIiOiIzNjcyMmU5ZS1mMjVjLTQ3ZDQtYmU1Yy0wNWRkYjUwNTQ5NjEiLCJleHAiOjE3OTY0MTQwNDcsImlhdCI6MTc5NjMyNzY0N30.egiv6XIu2dgqVQzc7rRbFG3plb2Vky6WZ5lqq29S8N4"));
    }

    public static Stream<Arguments> providerUserAddresses() {
        return Stream.of(Arguments.of("36722e9e-f25c-47d4-be5c-05ddb5054961", "BazLayter",
                "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJlbWFpbCI6IkJhekxheXRlckB5YW5kZXguY29tIiwicm9sZSI6InVzZXIiLCJzdWIiOiIzNjcyMmU5ZS1mMjVjLTQ3ZDQtYmU1Yy0wNWRkYjUwNTQ5NjEiLCJleHAiOjE3OTY0MTQwNDcsImlhdCI6MTc5NjMyNzY0N30.egiv6XIu2dgqVQzc7rRbFG3plb2Vky6WZ5lqq29S8N4"));
    }

    public static Stream<Arguments> providerUserPostAddress() {
        return Stream.of(Arguments.of("36722e9e-f25c-47d4-be5c-05ddb5054961",
                "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJlbWFpbCI6IkJhekxheXRlckB5YW5kZXguY29tIiwicm9sZSI6InVzZXIiLCJzdWIiOiIzNjcyMmU5ZS1mMjVjLTQ3ZDQtYmU1Yy0wNWRkYjUwNTQ5NjEiLCJleHAiOjE3OTY0MTQwNDcsImlhdCI6MTc5NjMyNzY0N30.egiv6XIu2dgqVQzc7rRbFG3plb2Vky6WZ5lqq29S8N4",
                "Дом", "Манхеттен",
                "NikolayCeidj st",
                "770",
                "707",
                "BazLayter",
                "89001000111",
                true,
                "2026-12-04T00:49:20Z"));
    }

    public static Stream<Arguments> providerUserPostAndDeleteAddress() {
        return Stream.of(Arguments.of("36722e9e-f25c-47d4-be5c-05ddb5054961",
                "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJlbWFpbCI6IkJhekxheXRlckB5YW5kZXguY29tIiwicm9sZSI6InVzZXIiLCJzdWIiOiIzNjcyMmU5ZS1mMjVjLTQ3ZDQtYmU1Yy0wNWRkYjUwNTQ5NjEiLCJleHAiOjE3OTY0MTQwNDcsImlhdCI6MTc5NjMyNzY0N30.egiv6XIu2dgqVQzc7rRbFG3plb2Vky6WZ5lqq29S8N4",
                "Дом", "Манхеттен",
                "NikolayCeidj st",
                "770",
                "707",
                "BazLayter",
                "89001000111",
                true,
                "2026-12-04T00:49:20Z"));
    }

    public static Stream<Arguments> providerUserPatchAddress() {
        return Stream.of(Arguments.of("36722e9e-f25c-47d4-be5c-05ddb5054961",
                "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJlbWFpbCI6IkJhekxheXRlckB5YW5kZXguY29tIiwicm9sZSI6InVzZXIiLCJzdWIiOiIzNjcyMmU5ZS1mMjVjLTQ3ZDQtYmU1Yy0wNWRkYjUwNTQ5NjEiLCJleHAiOjE3OTY0MTQwNDcsImlhdCI6MTc5NjMyNzY0N30.egiv6XIu2dgqVQzc7rRbFG3plb2Vky6WZ5lqq29S8N4",
                "Дом", "Манхеттен",
                "NikolayCeidj st",
                "770",
                "707",
                "BazLayter",
                "89001000111",
                true,
                "2026-12-04T00:49:20Z", "Минск", "121"));
    }

    public static Stream<Arguments> providerPickupPoint() {
        return Stream.of(Arguments.of("660e8400-e29b-41d4-a716-446655440002",
                "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJlbWFpbCI6IkJhekxheXRlckB5YW5kZXguY29tIiwicm9sZSI6InVzZXIiLCJzdWIiOiIzNjcyMmU5ZS1mMjVjLTQ3ZDQtYmU1Yy0wNWRkYjUwNTQ5NjEiLCJleHAiOjE3OTY0MTQwNDcsImlhdCI6MTc5NjMyNzY0N30.egiv6XIu2dgqVQzc7rRbFG3plb2Vky6WZ5lqq29S8N4"));
    }

    public static Stream<Arguments> providerPickupPoints() {
        return Stream.of(Arguments.of(
                "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJlbWFpbCI6IkJhekxheXRlckB5YW5kZXguY29tIiwicm9sZSI6InVzZXIiLCJzdWIiOiIzNjcyMmU5ZS1mMjVjLTQ3ZDQtYmU1Yy0wNWRkYjUwNTQ5NjEiLCJleHAiOjE3OTY0MTQwNDcsImlhdCI6MTc5NjMyNzY0N30.egiv6XIu2dgqVQzc7rRbFG3plb2Vky6WZ5lqq29S8N4"));
    }

}
