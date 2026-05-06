<template>
  <el-container class="layout">
    <el-aside width="240px" class="sidebar">
      <div class="logo">
        <div class="logo-icon"><el-icon><CoffeeCup /></el-icon></div>
        <span>书咖图书</span>
      </div>
      <el-menu router :default-active="$route.path" background-color="transparent" text-color="#dbeafe" active-text-color="#fff">
        <el-menu-item index="/admin/dashboard"><el-icon><DataLine /></el-icon><span>数据看板</span></el-menu-item>
        <el-menu-item index="/admin/books"><el-icon><Collection /></el-icon><span>图书管理</span></el-menu-item>
        <el-menu-item index="/admin/readers"><el-icon><UserFilled /></el-icon><span>读者管理</span></el-menu-item>
        <el-menu-item index="/admin/borrows"><el-icon><Tickets /></el-icon><span>借阅管理</span></el-menu-item>
        <el-menu-item index="/admin/profile"><el-icon><Setting /></el-icon><span>个人中心</span></el-menu-item>
      </el-menu>
    </el-aside>
    <el-container class="layout-body" direction="vertical">
      <LayoutTop title="书咖图书管理系统" subtitle="管理员工作台" profile-path="/admin/profile" />
      <el-main class="main"><router-view /></el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import LayoutTop from '../../components/LayoutTop.vue'
</script>
