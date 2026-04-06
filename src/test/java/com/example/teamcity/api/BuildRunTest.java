package com.example.teamcity.api;

import com.example.teamcity.api.enums.Endpoint;
import com.example.teamcity.api.models.*;
import com.example.teamcity.api.requests.unchecked.UncheckedBase;
import com.example.teamcity.api.spec.RequestSpecs;
import com.example.teamcity.api.spec.ResponseSpecs;
import org.testng.annotations.Test;


import java.util.List;

import static com.example.teamcity.api.enums.Endpoint.BUILD_QUEUE;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;


    @Test(groups = {"Regression"})
    public class BuildRunTest extends BaseApiTest {
        private Step helloWorldStep() {
            return Step.builder()
                    .name("hello")
                    .properties(
                            Properties.builder()
                                    .property(List.of(
                                            Property.builder()
                                                    .name("script.content")
                                                    .value("echo 'Hello World'")
                                                    .build()
                                    ))
                                    .build()
                    )
                    .build();
        }

        @Test(description = "User should be able to create build and successfully run it", groups = {"Positive", "CRUD"})
        public void userCreatesBuildRunTest() {
            steps.superUserCreatesProject();
            var buildType = steps.superUserCreatesBuildType();
            var queuedBuild = superUserCheckedRequests.<Build>getRequest(BUILD_QUEUE)
                    .create(Build.builder()
                            .buildType(BuildTypeRef.builder().id(buildType.getId()).build())
                            .build());

            Build finished = waitUntilFinished(queuedBuild.getId());

            assertThat(finished.getStatus(), is("SUCCESS"));


        }

        private Build waitUntilFinished(long buildId) {

            long timeoutMs = 120_000;   // максимум 2 минуты
            long intervalMs = 2_000;    // проверка каждые 2 секунды

            long start = System.currentTimeMillis();

            while (System.currentTimeMillis() - start < timeoutMs) {

                Build build = superUserCheckedRequests.<Build>getRequest(Endpoint.BUILDS)
                        .read("id:"+ String.valueOf(buildId));

                if ("finished".equalsIgnoreCase(build.getState())) {
                    if (!"SUCCESS".equalsIgnoreCase(build.getStatus())) {
                        throw new AssertionError("Build finished with status: " + build.getStatus());
                    }
                    return build;
                }

                try {
                    Thread.sleep(intervalMs);
                } catch (InterruptedException ignored) {
                }

            }
                throw new AssertionError("Build did not finish within timeout. buildId=" + buildId);
            }
        }




