/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */

package org.apache.iotdb;

import java.util.Collections;
import org.apache.iotdb.isession.SessionDataSet;
import org.apache.iotdb.isession.pool.SessionDataSetWrapper;
import org.apache.iotdb.isession.util.Version;
import org.apache.iotdb.rpc.IoTDBConnectionException;
import org.apache.iotdb.rpc.StatementExecutionException;
import org.apache.iotdb.session.Session;
import org.apache.iotdb.session.pool.SessionPool;

public class TreeExample {
  static String nodeUrls = "172.20.31.16:6667";
  static String user = "root";
  static String password = "TimechoDB@2021";

  private static Session session;

  public static void main(String[] args)
      throws IoTDBConnectionException, StatementExecutionException {

    // sessionExample
    sessionExample();

    // sessionPoolExample
    // sessionPoolExample();
  }

  public static void sessionExample() throws IoTDBConnectionException, StatementExecutionException {
    System.out.print("使用 Session...\n");
    session =
        new Session.Builder()
            .nodeUrls(Collections.singletonList(nodeUrls))
            .username(user)
            .password(password)
            .enableAutoFetch(true)
            .version(Version.V_1_0)
            .fetchSize(1024)
            .build();
    session.open(false);
    session.setFetchSize(10000);

    session.executeNonQueryStatement("insert into root.sg1.d1(timestamp,s1) values(200, 1)");

    try (SessionDataSet dataSet = session.executeQueryStatement("show timeseries")) {
      System.out.println(dataSet.getColumnNames());
      while (dataSet.hasNext()) {
        System.out.println(dataSet.next());
      }
    }

    session.close();
    System.out.print("----\n\n");
  }

  public static void sessionPoolExample()
      throws IoTDBConnectionException, StatementExecutionException {
    System.out.print("使用 SessionPool...\n");

    SessionPool sessionPool =
        new SessionPool.Builder()
            .nodeUrls(Collections.singletonList(nodeUrls))
            .user(user)
            .password(password)
            .maxSize(3)
            .build();

    SessionDataSetWrapper wrapper = sessionPool.executeQueryStatement("show cluster");

    while (wrapper.hasNext()) {
      System.out.println(wrapper.next());
    }

    sessionPool.close();
    System.out.print("----\n\n");
  }
}
