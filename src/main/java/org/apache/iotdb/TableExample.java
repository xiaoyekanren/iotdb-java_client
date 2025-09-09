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
import org.apache.iotdb.isession.ITableSession;
import org.apache.iotdb.isession.SessionDataSet;
import org.apache.iotdb.isession.pool.ITableSessionPool;
import org.apache.iotdb.session.TableSessionBuilder;
import org.apache.iotdb.session.pool.TableSessionPoolBuilder;

public class TableExample {
  static String nodeUrls = "172.20.31.16:6667";
  static String user = "root";
  static String password = "TimechoDB@2021";

  public static void main(String[] args) throws Exception {
    // session
    sessionExample();

    // session pool
    sessionPoolExample();
  }

  public static void sessionExample() throws Exception {
    try (ITableSession tableSession =
        new TableSessionBuilder()
            .nodeUrls(Collections.singletonList(nodeUrls))
            .username(user)
            .password(password)
            .build()) {
      System.out.print("使用 ITableSession...\n");

      SessionDataSet dataSet = tableSession.executeQueryStatement("show cluster");
      while (dataSet.hasNext()) {
        System.out.println(dataSet.next());
      }

      System.out.print("----\n\n");
    }
  }

  public static void sessionPoolExample() throws Exception {
    try (ITableSessionPool tableSessionPool =
        new TableSessionPoolBuilder()
            .nodeUrls(Collections.singletonList(nodeUrls))
            .user(user)
            .password(password)
            .build()) {
      System.out.print("使用 ITableSessionPool...\n");

      ITableSession tableSession = tableSessionPool.getSession();

      SessionDataSet dataSet = tableSession.executeQueryStatement("show cluster");
      while (dataSet.hasNext()) {
        System.out.println(dataSet.next());
      }
    }

    System.out.print("----\n\n");
  }
}
