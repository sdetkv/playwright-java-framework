package com.framework.api.services;

import com.framework.api.ApiResponse;
import com.framework.api.model.Post;

import java.util.Map;

/** Every endpoint that touches /posts lives here. Tests call these methods, not raw HTTP. */
public final class PostsApi extends BaseApiService {

    private static final String POSTS = "/posts";

    public ApiResponse listPosts(int userId) {
        return client().get(POSTS, Map.<String, Object>of("userId", userId));
    }

    public ApiResponse getPost(int id) {
        return client().get(POSTS + "/" + id);
    }

    public ApiResponse createPost(Post post) {
        return client().post(POSTS, post);
    }

    public ApiResponse updatePost(int id, Post post) {
        return client().put(POSTS + "/" + id, post);
    }

    public ApiResponse deletePost(int id) {
        return client().delete(POSTS + "/" + id);
    }
}
