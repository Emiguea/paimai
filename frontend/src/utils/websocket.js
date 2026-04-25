import SockJS from 'sockjs-client'
import Stomp from 'stompjs'
import { ref } from 'vue'

class WebSocketService {
  constructor() {
    this.connected = ref(false)
    this.stompClient = null
    this.subscriptions = new Map()
  }
  
  connect() {
    return new Promise((resolve, reject) => {
      if (this.connected.value && this.stompClient) {
        resolve(this.stompClient)
        return
      }
      
      const socket = new SockJS('/ws')
      this.stompClient = Stomp.over(socket)
      
      this.stompClient.connect({},
        () => {
          this.connected.value = true
          console.log('WebSocket connected')
          resolve(this.stompClient)
        },
        (error) => {
          this.connected.value = false
          console.error('WebSocket connection error:', error)
          reject(error)
        }
      )
    })
  }
  
  disconnect() {
    if (this.stompClient && this.stompClient.connected) {
      this.stompClient.disconnect(() => {
        this.connected.value = false
        console.log('WebSocket disconnected')
      })
    }
    this.subscriptions.clear()
  }
  
  subscribe(topic, callback) {
    if (!this.stompClient || !this.stompClient.connected) {
      console.warn('Not connected to WebSocket')
      return null
    }
    
    const subscription = this.stompClient.subscribe(topic, (message) => {
      try {
        const data = JSON.parse(message.body)
        callback(data)
      } catch (e) {
        callback(message.body)
      }
    })
    
    this.subscriptions.set(topic, subscription)
    return subscription
  }
  
  unsubscribe(topic) {
    const subscription = this.subscriptions.get(topic)
    if (subscription) {
      subscription.unsubscribe()
      this.subscriptions.delete(topic)
    }
  }
  
  subscribeToAuction(itemId, callback) {
    return this.subscribe(`/topic/auction/${itemId}`, callback)
  }
  
  subscribeToAllAuctions(callback) {
    return this.subscribe('/topic/auction/all', callback)
  }
  
  subscribeToAuctionTimer(itemId, callback) {
    return this.subscribe(`/topic/auction/timer/${itemId}`, callback)
  }
  
  subscribeToAuctionEvents(callback) {
    return this.subscribe('/topic/auction/events', callback)
  }
  
  subscribeToBuyerOrders(buyerId, callback) {
    return this.subscribe(`/topic/orders/buyer/${buyerId}`, callback)
  }
  
  subscribeToSellerOrders(sellerId, callback) {
    return this.subscribe(`/topic/orders/seller/${sellerId}`, callback)
  }
  
  subscribeToPayment(paymentId, callback) {
    return this.subscribe(`/topic/payments/${paymentId}`, callback)
  }
}

const webSocketService = new WebSocketService()
export default webSocketService
