package com.xugu.mapper;

import com.xugu.entity.TabDruid;
import com.xugu.utils.Utils;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.orm.hibernate3.SessionFactoryUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * @Author: Gosin  多线程连接池测试插入数据时间。
 * @Date: 2020/9/21 9:42
 */
public class ThreadPoolSaveAllTaskTest implements Runnable {

    private static final Logger LOGGER = LoggerFactory.getLogger(ThreadPoolSaveAllTaskTest.class);

    /**
     *  插入记录数
     */

    private int recordNumber=500;

    /**
     * 线程数
     */
    private  int threadNumber=1;

    /**
     *线程池
     */
    private int threadPoolShutdownTimeout=30;


    @Override
    @Test
    public void run() {
            LOGGER.info("当前测试任务:{}",this.getClass());
            doSaveAll();
    }

    private void doSaveAll(){
        LOGGER.info("单次插入记录数：{}条", recordNumber);
        LOGGER.info("使用线程数：{}个", threadNumber);
        LOGGER.info("线程池关闭超时时间：{}分钟", threadPoolShutdownTimeout);
        long startTimeMillis = System.currentTimeMillis();
        ExecutorService executorService = Executors.newFixedThreadPool(threadNumber);
        LOGGER.info("线程池初始化完成，开始执行任务");
        Utils utils = new Utils();

        for (int i = 0; i < threadNumber; ++i) {
            executorService.execute(() -> {
                List<TabDruid> tabDruidList = new ArrayList<>(recordNumber);
                for (int j = 0; j < recordNumber; ++j) {
                    String uuid = UUID.randomUUID().toString();
                    TabDruid tabDruid = new TabDruid();
                    tabDruid.setCol1(uuid);
                    tabDruid.setCol2(uuid);
                    tabDruidList.add(tabDruid);
                }
                Session session = utils.openSession();
                LOGGER.info("已生成{}条测试记录，正在向数据库插入数据", recordNumber);
                //手动开启事务
                Transaction transaction = session.beginTransaction();
                for(int j = 0; j < tabDruidList.size(); j++) {
                    session.save(tabDruidList.get(j));
                    if (j % 500 == 0) {
                        session.flush();
                        session.clear();
                    }
                }
                session.flush();
                session.clear();
                //提交事务
                transaction.commit();
                LOGGER.info("向数据库插入{}条数据完成", recordNumber);
            });
        }

        try {
            executorService.shutdown();
            executorService.awaitTermination(threadPoolShutdownTimeout, TimeUnit.MINUTES);
            long totalSeconds = (System.currentTimeMillis() - startTimeMillis) / 1000;
            LOGGER.info("测试执行完成，单次插入记录数：{}，使用线程数：{}，消耗时间：{}秒", recordNumber, threadNumber, totalSeconds);
        } catch (InterruptedException e) {
            LOGGER.error("线程池关闭异常", e);
        }
    }
}
