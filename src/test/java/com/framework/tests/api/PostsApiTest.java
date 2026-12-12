package com.framework.tests.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.framework.api.ApiResponse;
import com.framework.api.model.Post;
import com.framework.api.services.PostsApi;
import com.framework.base.BaseApiTest;
import com.framework.config.ConfigManager;
import com.framework.data.TestDataReader;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;

@Feature("Posts API")
public class PostsApiTest extends BaseApiTest {

    @DataProvider(name = "postsData", parallel = true)
    public Object[][] postsData() {
        return TestDataReader.toDataProvider(
                TestDataReader.load(ConfigManager.get("api.testdata.file")));
    }

    @Test(dataProvider = "postsData", description = "Single post returns the expected owner")
    @Story("Get single post")
    @Severity(SeverityLevel.CRITICAL)
    public void getPostReturnsExpectedOwner(Map<String, String> data) {
        int id = Integer.parseInt(data.get("id"));
        int expectedUserId = Integer.parseInt(data.get("expectedUserId"));

        ApiResponse response = new PostsApi().getPost(id);

        assertEquals(response.status(), 200);
        Post post = response.as(Post.class);
        assertEquals(post.id(), Integer.valueOf(id));
        assertEquals(post.userId(), Integer.valueOf(expectedUserId));
        assertFalse(post.title().isBlank(), "Title should not be empty");
    }

    @Test(description = "Filtering by userId returns only that user's posts")
    @Story("List posts")
    @Severity(SeverityLevel.NORMAL)
    public void listPostsFiltersByUser() {
        ApiResponse response = new PostsApi().listPosts(1);

        assertEquals(response.status(), 200);
        JsonNode items = response.json();
        assertEquals(items.size(), 10);
        items.forEach(item -> assertEquals(item.get("userId").asInt(), 1));
    }

    @Test(description = "Creating a post returns 201 and echoes the title")
    @Story("Create post")
    @Severity(SeverityLevel.CRITICAL)
    public void createPostReturnsCreatedResource() {
        Post newPost = new Post(null, 1, "Framework API test", "Created by automated test");

        ApiResponse response = new PostsApi().createPost(newPost);

        assertEquals(response.status(), 201);
        Post created = response.as(Post.class);
        assertNotNull(created.id(), "Server should assign an id");
        assertEquals(created.title(), "Framework API test");
    }

    @Test(description = "Unknown post returns 404")
    @Story("Get single post")
    @Severity(SeverityLevel.NORMAL)
    public void getMissingPostReturnsNotFound() {
        ApiResponse response = new PostsApi().getPost(9999);

        assertEquals(response.status(), 404);
    }

    @Test(description = "Deleting a post returns 200")
    @Story("Delete post")
    @Severity(SeverityLevel.NORMAL)
    public void deletePostSucceeds() {
        ApiResponse response = new PostsApi().deletePost(1);

        assertEquals(response.status(), 200);
    }
}
