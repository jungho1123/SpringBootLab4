package com.inspirecamp7.myspringboot4lab.runner;

import com.inspirecamp7.myspringboot4lab.config.MyEnvironment;
import com.inspirecamp7.myspringboot4lab.properties.MyPropProperties;
import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class MyPropRunner implements ApplicationRunner {

//    @Value("${myprop.username}")
//    String username;
//    @Value("${myprop.port}")
//    int port;

    private final MyPropProperties myPropProperties;
    private final MyEnvironment myEnv;

    public MyPropRunner(MyPropProperties myPropProperties, MyEnvironment myEnv) {
        this.myPropProperties = myPropProperties;
        this.myEnv = myEnv;
    }



    @Override
    public void run(ApplicationArguments args) throws Exception {
//        System.out.println(username);
//        System.out.println(port);

        //2026-11-26T12:09:06.739+09:00  INFO 774060 --- [MySpringBoot4LabProject] [  restartedMain] c.i.m.runner.MyPropRunner                : MyPropRunner username = springboot
        //2026-11-26T12:09:06.739+09:00  INFO 774060 --- [MySpringBoot4LabProject] [  restartedMain] c.i.m.runner.MyPropRunner                : MyPropRunner port = 36


//        2026-11-26T12:27:53.255+09:00  INFO 784289 --- [MySpringBoot4LabProject] [  restartedMain] c.i.m.runner.MyPropRunner                : MyPropRunner username = springboot
//        2026-11-26T12:27:53.255+09:00  INFO 784289 --- [MySpringBoot4LabProject] [  restartedMain] c.i.m.runner.MyPropRunner                : MyPropRunner port = 46
//        2026-11-26T12:27:53.255+09:00  INFO 784289 --- [MySpringBoot4LabProject] [  restartedMain] c.i.m.runner.MyPropRunner                : mode:운영환경
        log.info("MyPropRunner username = {}", myPropProperties.getUsername());
        log.info("MyPropRunner port = {}", myPropProperties.getPort());
        log.info("mode:{}",myEnv.getMode());

        //2026-11-26T12:25:41.165+09:00  INFO 783474 --- [MySpringBoot4LabProject] [  restartedMain] c.i.m.runner.MyPropRunner                : MyPropRunner username = springboot
        //2026-11-26T12:25:41.165+09:00  INFO 783474 --- [MySpringBoot4LabProject] [  restartedMain] c.i.m.runner.MyPropRunner                : MyPropRunner port = 67
        //2026-11-26T12:25:41.165+09:00  INFO 783474 --- [MySpringBoot4LabProject] [  restartedMain] c.i.m.runner.MyPropRunner                : mode:test
        //2026-11-26T12:25:41.165+09:00 DEBUG 783474 --- [MySpringBoot4LabProject] [  restartedMain] c.i.m.runner.MyPropRunner                : MyPropRunner username = springboot
        //2026-11-26T12:25:41.165+09:00 DEBUG 783474 --- [MySpringBoot4LabProject] [  restartedMain] c.i.m.runner.MyPropRunner                : MyPropRunner port = 67
        //2026-11-26T12:25:41.166+09:00 DEBUG 783474 --- [MySpringBoot4LabProject] [  restartedMain] c.i.m.runner.MyPropRunner                : mode:test
        log.debug("MyPropRunner username = {}", myPropProperties.getUsername());
        log.debug("MyPropRunner port = {}", myPropProperties.getPort());
        log.debug("mode:{}",myEnv.getMode());
    // 2026-11-26T12:33:02.822+09:00  INFO 785962 --- [MySpringBoot4LabProject] [           main] c.i.m.runner.MyPropRunner                : MyPropRunner username = Springfw
        //2026-11-26T12:33:02.822+09:00  INFO 785962 --- [MySpringBoot4LabProject] [           main] c.i.m.runner.MyPropRunner                : MyPropRunner port = 10
        //2026-11-26T12:33:02.822+09:00  INFO 785962 --- [MySpringBoot4LabProject] [           main] c.i.m.runner.MyPropRunner                : mode:운영환경



    }
}
