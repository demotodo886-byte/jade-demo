import { createWebHistory, createRouter } from "vue-router";

const routes = [
    {
        path: "/JadeStartPage", // 父路由路径
        component: () => import("@/views/startPage.vue"),
        children: [
            // 子路由用相对路径（不带 /），且归属到 /JadeStartPage 下
            { path: "register", component: () => import("@/component/registerComponent.vue") },
            { path: "login", component: () => import("@/component/loginComponent.vue") },
            // 父路由 /JadeStartPage 刷新时，默认跳转到 login 子路由
            { path: "", redirect: "login" }
        ]
    },
    {
        path: "/JadeStartPage/main", // 主页面父路由
        component: () => import("@/views/main.vue"),
        children: [
            // 子路由全部改为相对路径，归属到 /JadeStartPage/main 下
            { path: "notRole", component: () => import("@/component/main/user/notRolePage.vue") },
            { path: "jp_user_meet_reserve", component: () => import("@/component/main/user/meet_reserve.vue") },
            { path: "jp_user_reserve_search", component: () => import("@/component/main/user/reserve_search.vue") },
            { path: "jp_staff_schedule", component: () => import("@/component/main/admin/staff_schedule.vue") },
            { path: "jp_meeting_room_mange", component: () => import("@/component/main/admin/dept_meeting_room_mgmt.vue") },
            { path: "jp_user_approve_mange", component: () => import("@/component/main/admin/jp_user_approve_mange.vue") },
        ]
    },
    // 根路由重定向到 login 子路由（保持原有逻辑）
    { path: "/", redirect: "/JadeStartPage/login" }
];

const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes
});

export default router;