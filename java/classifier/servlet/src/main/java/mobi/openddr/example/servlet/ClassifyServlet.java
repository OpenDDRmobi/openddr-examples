/*
 * Copyright (c) 2011-2021 OpenDDR LLC and others. All rights reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing,
 *  software distributed under the License is distributed on an
 *  "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 *  KIND, either express or implied.  See the License for the
 *  specific language governing permissions and limitations
 *  under the License.
 */
package mobi.openddr.example.servlet;

import java.io.IOException;
import java.io.Writer;
import java.util.Collection;
import java.util.Enumeration;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import mobi.openddr.classifier.Classifier;
import mobi.openddr.classifier.loader.LoaderOption;
import mobi.openddr.classifier.model.Device;

/**
 * @version 1.5
 * @author Reza Naghibi
 * @author Werner Keil
 */
public class ClassifyServlet extends HttpServlet {

	/**
	 * 
	 */
	private static final long serialVersionUID = -5231604595735057872L;

	private static final String DEFAULT_URL = "https://openddrmobi.github.io/data/latest/";
	
	private static final Logger log = LogManager.getLogger(ClassifyServlet.class);
	
	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		String ua = request.getParameter("ua");

		if (ua == null || ua.isEmpty()) {
			ua = request.getHeader("User-Agent");
		}

		log.info("classify() ua: '" + ua + "'");
		
		Enumeration<String> requestHeaderNames = request.getHeaderNames();

	    if (requestHeaderNames != null) {
	            while (requestHeaderNames.hasMoreElements()) {
	            	String headerName = requestHeaderNames.nextElement();    
	            	System.out.println(headerName + ": " + request.getHeader(headerName));
	            }
	    }
	
        final String ch = request.getHeader("sec-ch-ua");
        System.out.println("classify() ch: '" + ch + "'");
        
		long start = System.nanoTime();
		final Classifier classifier = Classifier.builder().with(LoaderOption.URL, DEFAULT_URL).build();
		final Device device = classifier.classifyDevice(ua);
		long diff = (System.nanoTime() - start) / 1000;

		final StringBuilder sb = new StringBuilder();
		sb.append("\n{\n\"success\":true,\n\"user-agent\":\"").append(ua).append("\",\n\"time_microseconds\":");
		sb.append(diff).append(",\n\"result\":").append(device.toString()).append("\n}");

		response.setHeader("Content-Type", "application/json");
		//response.setHeader("Accept-CH", "Viewport-Width, Width");
		
		Collection<String> responseHeaderNames = response.getHeaderNames();
	    if (responseHeaderNames != null) {
	    	for (String responseHeaderName : responseHeaderNames) {                
            	System.out.println(responseHeaderName + ": " + response.getHeader(responseHeaderName));
            }
	    } else {
	    	System.out.println("No Response Headers");
	    }
		    
		Writer writer = response.getWriter();		
		writer.write(sb.toString());
		writer.flush();
	}
}
