package com.example.teamcity.api.generators;

import com.example.teamcity.api.annotations.Optional;
import com.example.teamcity.api.annotations.Parameterizable;
import com.example.teamcity.api.annotations.Random;
import com.example.teamcity.api.models.BaseModel;
import com.example.teamcity.api.models.TestData;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.ParameterizedType;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class TestDataGenerator {


    /**
     * The main method for generating test data.
     *
     * If a field is annotated with {@code Optional}, it is skipped. Otherwise:
     *
     * 1) If a field is annotated with {@code Parameterizable} and parameters were passed to the method,
     *    the parameters are assigned sequentially as such fields are encountered.
     *    For example, if four fields annotated with {@code Parameterizable} are encountered during
     *    generation, but only three parameters were provided, values will be assigned only to the first
     *    three fields, in the order the parameters were passed.
     *    Therefore, the order of fields in the {@code @Data} class is important.
     *
     * 2) Otherwise, if a field is annotated with {@code Random} and its type is {@code String},
     *    it is populated with random data.
     *
     * 3) Otherwise, if the field is a subclass of {@link BaseModel}, it is generated recursively
     *    by calling the {@code generate} method.
     *
     * 4) Otherwise, if the field is a {@code List} whose generic type is a subclass of {@link BaseModel},
     *    it is initialized with a single element generated recursively by calling the {@code generate} method.
     * The {@code generatedModels} parameter is passed when multiple entities are generated in a loop.
     * It contains entities generated in previous steps and allows reuse of already generated entities
     * when generating complex objects that reference them as fields.
     * This logic applies only to cases 3 and 4.
     *
     * For example, if {@code NewProjectDescription} was generated earlier and passed via
     * {@code generatedModels} while generating a {@code BuildType}, it will be reused for the
     * {@code NewProjectDescription project} field instead of generating a new instance.
     */
    /**
     * Generates test data for a model using reflection.
     *
     * Fields annotated with {@code Optional} are skipped.
     * {@code Parameterizable} fields are filled sequentially from provided parameters.
     * {@code Random} String fields are populated with random values.
     * Fields of type {@link BaseModel} (or lists of it) are generated recursively.
     *
     * Previously generated models can be reused via {@code generatedModels}
     * to avoid creating duplicate nested objects.
     */
    public static <T extends BaseModel> T generate(List<BaseModel> generatedModels, Class<T> generatorClass,
                                                   Object... parameters) {
        try {
            var instance = generatorClass.getDeclaredConstructor().newInstance();
            for (var field : generatorClass.getDeclaredFields()) {
                field.setAccessible(true);
                if (!field.isAnnotationPresent(Optional.class)) {
                    var generatedClass = generatedModels.stream().filter(m
                            -> m.getClass().equals(field.getType())).findFirst();
                    if (field.isAnnotationPresent(Parameterizable.class) && parameters.length > 0) {
                        field.set(instance, parameters[0]);
                        parameters = Arrays.copyOfRange(parameters, 1, parameters.length);
                    } else if (field.isAnnotationPresent(Random.class)) {
                        if (String.class.equals(field.getType())) {
                            field.set(instance, RandomData.getString());
                        }
                    } else if (BaseModel.class.isAssignableFrom(field.getType())) {
                        var finalParameters = parameters;
                        field.set(instance, generatedClass.orElseGet(() -> generate(
                                generatedModels, field.getType().asSubclass(BaseModel.class), finalParameters)));
                    } else if (List.class.isAssignableFrom(field.getType())) {
                        if (field.getGenericType() instanceof ParameterizedType pt) {
                            var typeClass = (Class<?>) pt.getActualTypeArguments()[0];
                            if (BaseModel.class.isAssignableFrom(typeClass)) {
                                var finalParameters = parameters;
                                field.set(instance, generatedClass.map(List::of).orElseGet(() -> List.of(generate(
                                        generatedModels, typeClass.asSubclass(BaseModel.class), finalParameters))));
                            }
                        }
                    }
                }
                field.setAccessible(false);
            }
            return instance;
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException
                 | NoSuchMethodException e) {
            throw new IllegalStateException("Cannot generate test data", e);
        }
    }

    // Метод, чтобы сгенерировать одну сущность. Передает пустой параметр generatedModels
    public static <T extends BaseModel> T generate(Class<T> generatorClass, Object... parameters) {
        return generate(Collections.emptyList(), generatorClass, parameters);
    }
    public static TestData generate() {
        // Идем по всем полям TestData и для каждого, кто наследник BaseModel вызывыем generate() c передачей уже сгенерированных сущностей
        try {
            var instance = TestData.class.getDeclaredConstructor().newInstance();
            var generatedModels = new ArrayList<BaseModel>();
            for (var field: TestData.class.getDeclaredFields()) {
                field.setAccessible(true);
                if (BaseModel.class.isAssignableFrom(field.getType())) {
                    var generatedModel = generate(generatedModels, field.getType().asSubclass(BaseModel.class));
                    field.set(instance, generatedModel);
                    generatedModels.add(generatedModel);
                }
                field.setAccessible(false);
            }
            return instance;
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
            throw new IllegalStateException("Cannot generate test data", e);
        }
    }



}
