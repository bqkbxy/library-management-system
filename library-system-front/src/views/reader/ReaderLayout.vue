<template>
  <el-container class="layout">
    <el-aside width="240px" class="sidebar">
      <div class="logo">
        <div class="logo-icon"><el-icon><CoffeeCup /></el-icon></div>
        <span>书咖图书</span>
      </div>
      <el-menu router :default-active="$route.path" background-color="transparent" text-color="#dbeafe" active-text-color="#fff">
        <el-menu-item index="/reader/books"><el-icon><Collection /></el-icon><span>可借图书</span></el-menu-item>
        <el-menu-item index="/reader/borrowed"><el-icon><Tickets /></el-icon><span>我的借阅</span></el-menu-item>
        <el-menu-item index="/reader/profile"><el-icon><Setting /></el-icon><span>个人中心</span></el-menu-item>
      </el-menu>
    </el-aside>
    <el-container class="layout-body" direction="vertical">
      <LayoutTop title="书咖图书管理系统" subtitle="读者中心" profile-path="/reader/profile" />
      <el-main class="main"><router-view /></el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import LayoutTop from '../../components/LayoutTop.vue'
</script>
