package guru.nicks.commons.cucumber;

import guru.nicks.commons.cucumber.world.TextWorld;

import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.test.context.ContextConfiguration;

/**
 * Initializes Spring context for the whole test suite. Therefore, initializes beans shared by all scenarios. Mocking
 * should be done inside step definition classes to let them program a different behavior.
 */
@CucumberContextConfiguration
@ContextConfiguration(classes = {
        // scenario-scoped states
        TextWorld.class
})
public class CucumberBootstrap {
}
