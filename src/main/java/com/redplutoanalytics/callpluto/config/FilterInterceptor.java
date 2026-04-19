package com.redplutoanalytics.callpluto.config;

import java.time.LocalDate;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.redplutoanalytics.callpluto.dto.DashboardFilterDTO;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class FilterInterceptor implements HandlerInterceptor {
	
	@Override
	  public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
	    DashboardFilterDTO filters = new DashboardFilterDTO();
	 
	    filters.setDepartment(request.getParameter("department"));
	    filters.setRmName(request.getParameter("rm_name"));
	    filters.setProduct(request.getParameter("product"));
	    filters.setRegion(request.getParameter("region"));
	    filters.setCallType(request.getParameter("call_type"));
	 
	    String startDateStr = request.getParameter("startDate");
	    String endDateStr = request.getParameter("endDate");
	    if (startDateStr != null && !startDateStr.isBlank()) {
	      filters.setStartDate(LocalDate.parse(startDateStr));
	    }
	    if (endDateStr != null && !endDateStr.isBlank()) {
	      filters.setEndDate(LocalDate.parse(endDateStr));
	    }
	 
	    String tf = request.getParameter("timeFilter");
	    if ((startDateStr == null || startDateStr.isBlank()) && (endDateStr == null || endDateStr.isBlank())) {
	      filters.setTimeFilter(tf == null || tf.isBlank() ? "currentMonth" : tf);
	    } else {
	      filters.setTimeFilter("custom");
	    }
	 
	    request.setAttribute("dashboardFilters", filters);
	    return true;
	  }
	}
