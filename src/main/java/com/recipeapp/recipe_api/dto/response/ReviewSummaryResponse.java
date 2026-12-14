package com.recipeapp.recipe_api.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class ReviewSummaryResponse {

    private double average;
    private long count;
    private List<ReviewResponse> reviews;
}