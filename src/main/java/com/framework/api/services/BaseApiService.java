package com.framework.api.services;

import com.framework.api.ApiClient;
import com.framework.api.ApiManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Base class for API services, the API counterpart of BasePage.
 * The client is looked up on each call, so the service can be created before setup runs.
 */
public abstract class BaseApiService {

    protected final Logger log = LogManager.getLogger(getClass());

    protected ApiClient client() {
        return ApiManager.client();
    }
}
