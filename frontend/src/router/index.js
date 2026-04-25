import { createRouter, createWebHistory } from 'vue-router'
import Home from '../views/Home.vue'
import AuctionList from '../views/auction/AuctionList.vue'
import AuctionDetail from '../views/auction/AuctionDetail.vue'
import ItemManagement from '../views/admin/ItemManagement.vue'
import ItemForm from '../views/admin/ItemForm.vue'
import OrderList from '../views/order/OrderList.vue'
import OrderDetail from '../views/order/OrderDetail.vue'
import MyBids from '../views/bid/MyBids.vue'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: Home,
    meta: { title: '首页' }
  },
  {
    path: '/auctions/ongoing',
    name: 'OngoingAuctions',
    component: AuctionList,
    meta: { title: '正在拍卖', status: 'ongoing' }
  },
  {
    path: '/auctions/upcoming',
    name: 'UpcomingAuctions',
    component: AuctionList,
    meta: { title: '即将开始', status: 'upcoming' }
  },
  {
    path: '/auctions/ended',
    name: 'EndedAuctions',
    component: AuctionList,
    meta: { title: '已结束', status: 'ended' }
  },
  {
    path: '/auctions/:id',
    name: 'AuctionDetail',
    component: AuctionDetail,
    meta: { title: '拍卖详情' }
  },
  {
    path: '/admin/items',
    name: 'ItemManagement',
    component: ItemManagement,
    meta: { title: '拍品管理' }
  },
  {
    path: '/admin/items/create',
    name: 'CreateItem',
    component: ItemForm,
    meta: { title: '新增拍品' }
  },
  {
    path: '/admin/items/:id/edit',
    name: 'EditItem',
    component: ItemForm,
    meta: { title: '编辑拍品' }
  },
  {
    path: '/orders',
    name: 'OrderList',
    component: OrderList,
    meta: { title: '我的订单' }
  },
  {
    path: '/orders/:id',
    name: 'OrderDetail',
    component: OrderDetail,
    meta: { title: '订单详情' }
  },
  {
    path: '/bids',
    name: 'MyBids',
    component: MyBids,
    meta: { title: '我的竞价' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 在线拍卖平台` : '在线拍卖平台'
  next()
})

export default router
