// Copyright © Microsoft Corporation
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
//      http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.

package org.opengroup.osdu.unitservice.configuration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.boot.security.autoconfigure.web.servlet.SecurityFilterProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.filter.UrlHandlerFilter;

class TrailingSlashConfigurationTest {

    private final FilterRegistrationBean<UrlHandlerFilter> registration =
            new TrailingSlashConfiguration().azureTrailingSlashFilter();

    @ParameterizedTest
    @CsvSource({
            "/v3/info/, /v3/info",
            "/v3/info, /v3/info",
            "/, /",
            "/v3/unit/symbol/m%2Fs/, /v3/unit/symbol/m%2Fs"
    })
    void dropsOnlyTheTrailingSlash(String requested, String handled) throws Exception {
        MockFilterChain chain = new MockFilterChain();

        registration.getFilter().doFilter(
                new MockHttpServletRequest("GET", requested), new MockHttpServletResponse(), chain);

        assertEquals(handled, ((HttpServletRequest) chain.getRequest()).getRequestURI());
    }

    @Test
    void runsBeforeSpringSecurity() {
        assertTrue(registration.getOrder() < SecurityFilterProperties.DEFAULT_FILTER_ORDER);
    }
}
