package test.app;

import main.app.ApplicationContext;
import main.app.ApplicationInitializer;
import main.app.MainApplication;
import main.app.UserInteraction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;

import static org.mockito.Mockito.*;

class MainApplicationTest {

    @SuppressWarnings("unused")
    private ApplicationContext mockContext;
    @SuppressWarnings("unused")
    private ApplicationInitializer mockInitializer;
    @SuppressWarnings("unused")
    private UserInteraction mockUserInteraction;

    @BeforeEach
    void setUp() {
        mockContext = mock(ApplicationContext.class);
        mockInitializer = mock(ApplicationInitializer.class);
        mockUserInteraction = mock(UserInteraction.class);
    }

    @Test
    void testMain() {
        try (MockedConstruction<ApplicationContext> mockedContext = Mockito.mockConstruction(ApplicationContext.class, (mock, context) -> {
                    // Do nothing when initialize is called
                });
             MockedConstruction<ApplicationInitializer> mockedInitializer = Mockito.mockConstruction(ApplicationInitializer.class, (mock, context) -> {
                    doNothing().when(mock).initialize();
                });
             MockedConstruction<UserInteraction> mockedUserInteraction = Mockito.mockConstruction(UserInteraction.class, (mock, context) -> {
                    doNothing().when(mock).run();
                })) {

            MainApplication.main(new String[]{});

            // Verify interactions
            verify(mockedInitializer.constructed().get(0)).initialize();
            verify(mockedUserInteraction.constructed().get(0)).run();
        }
    }
}
