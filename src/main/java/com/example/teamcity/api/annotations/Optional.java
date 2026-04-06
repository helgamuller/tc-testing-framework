package com.example.teamcity.api.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
/**
 * Fields marked with this annotation wouldn't be generated with random or parametreasable value.
 * Value for those fields must be set manually
 */
public @interface Optional {
}
