package com.nursing.controller;

import com.nursing.common.vo.ApiResult;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Tag(name = "B站视频")
@RestController
@RequestMapping("/api/bilibili")
public class BilibiliController {

    private final RestTemplate restTemplate = new RestTemplate();

    @GetMapping("/search")
    public ApiResult<List<Map<String, Object>>> search(@RequestParam String keyword, @RequestParam(defaultValue = "1") int page) {
        try {
            String url = "https://api.bilibili.com/x/web-interface/search/type" +
                    "?search_type=video&keyword=" + java.net.URLEncoder.encode(keyword, "UTF-8") +
                    "&page=" + page + "&page_size=20";

            HttpHeaders headers = new HttpHeaders();
            headers.set("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");
            headers.set("Referer", "https://www.bilibili.com");

            ResponseEntity<Map> response = restTemplate.exchange(
                    url, HttpMethod.GET, new HttpEntity<>(headers), Map.class);

            Map<String, Object> body = response.getBody();
            if (body == null || !"0".equals(String.valueOf(body.get("code")))) {
                return ApiResult.fail(500, "B站API调用失败");
            }

            Map<String, Object> data = (Map<String, Object>) body.get("data");
            List<Map<String, Object>> result = (List<Map<String, Object>>) data.get("result");
            List<Map<String, Object>> list = new ArrayList<>();

            for (Map<String, Object> item : result) {
                Map<String, Object> v = new LinkedHashMap<>();
                v.put("bvid", item.get("bvid"));
                v.put("title", item.get("title"));
                v.put("description", item.get("description"));
                v.put("pic", item.get("pic"));
                v.put("duration", item.get("duration"));
                v.put("view", item.get("play"));
                v.put("author", item.get("author"));
                v.put("url", "https://www.bilibili.com/video/" + item.get("bvid"));
                list.add(v);
            }
            return ApiResult.ok(list);
        } catch (Exception e) {
            return ApiResult.fail(500, "搜索失败: " + e.getMessage());
        }
    }
}
