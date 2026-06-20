package com.clouddocs.search;

import com.clouddocs.auth.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {
  private final AuthService authService;
  private final SearchService searchService;

  @GetMapping
  public List<SearchResultResponse> search(Authentication authentication,
                                           @RequestParam(required = false) String q,
                                           @RequestParam(required = false) String type,
                                           @RequestParam(required = false) String from,
                                           @RequestParam(required = false) String to) {
    return searchService.search(authService.currentUser(authentication.getName()), q, type, from, to);
  }
}
