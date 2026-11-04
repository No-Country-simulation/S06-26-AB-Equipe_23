package br.com.appbit.appbit.config;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class RateLimitFilterTest {

    private final RateLimitFilter filter = new RateLimitFilter();

    @Test
    void loginAllowsTenRequestsPerMinutePerAddress() throws Exception {
        for (int requestNumber = 1; requestNumber <= 10; requestNumber++) {
            assertEquals(200, perform("POST", "/login", "203.0.113.10").getStatus());
        }

        MockHttpServletResponse blocked = perform("POST", "/login", "203.0.113.10");

        assertEquals(429, blocked.getStatus());
        assertEquals("application/json;charset=UTF-8", blocked.getContentType());
        assertEquals("60", blocked.getHeader("Retry-After"));
    }

    @Test
    void matchUsesItsOwnLimitAndOtherRoutesAreNotLimited() throws Exception {
        for (int requestNumber = 0; requestNumber < 30; requestNumber++) {
            assertEquals(200, perform("POST", "/match", "203.0.113.11").getStatus());
        }

        assertEquals(429, perform("POST", "/match", "203.0.113.11").getStatus());
        assertEquals(200, perform("POST", "/login", "203.0.113.11").getStatus());
        assertEquals(200, perform("GET", "/login", "203.0.113.11").getStatus());
    }

    private MockHttpServletResponse perform(String method, String path, String address) throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest(method, path);
        request.setServletPath(path);
        request.setRemoteAddr(address);
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        filter.doFilter(request, response, chain);

        if (response.getStatus() == 429) {
            assertNull(chain.getRequest());
        }
        return response;
    }
}
