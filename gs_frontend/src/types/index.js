/**
 * 類型定義（使用 JSDoc 註解）
 * 與後端 API 對應的所有類型
 */

/**
 * @typedef {Object} ApiResponse
 * @property {number} code
 * @property {string} message
 * @property {*} data
 */

/**
 * @typedef {Object} PageResponse
 * @property {Array} content
 * @property {Object} pageable
 * @property {number} totalPages
 * @property {number} totalElements
 * @property {number} number
 * @property {number} size
 * @property {boolean} first
 * @property {boolean} last
 * @property {boolean} empty
 */

/**
 * @typedef {Object} LoginRequest
 * @property {string} email
 * @property {string} password
 */

/**
 * @typedef {Object} RegisterRequest
 * @property {string} name
 * @property {string} phone
 * @property {string} email
 * @property {string} password
 */

/**
 * @typedef {Object} AuthResult
 * @property {string} accessToken
 * @property {string} refreshToken
 * @property {number} memberId
 * @property {string} name
 * @property {string} role
 */

/**
 * @typedef {Object} Member
 * @property {number} id
 * @property {string} name
 * @property {string} phone
 * @property {string} email
 * @property {string} role
 * @property {string} createdTime
 * @property {string} updatedTime
 */

/**
 * @typedef {Object} TicketPlan
 * @property {number} id
 * @property {string} facilityName
 * @property {string} title
 * @property {number} period
 * @property {number} price
 * @property {string} rewardRateTitle
 * @property {string} status
 * @property {string} createdTime
 * @property {string} updatedTime
 */

/**
 * @typedef {Object} Order
 * @property {number} orderId
 * @property {string} orderNo
 * @property {string} ticketPlanTitle
 * @property {number} originalPrice
 * @property {number} pointRedeemed
 * @property {number} amountToPay
 * @property {string} status
 * @property {string|null} paymentUrl
 * @property {string} expireTime
 * @property {string} createdTime
 */

/**
 * @typedef {Object} PurchasedTicket
 * @property {number} id
 * @property {string} ticketNo
 * @property {string} ticketPlanTitle
 * @property {string} facility
 * @property {string} status
 * @property {string} activationDate
 * @property {string} expiryDate
 * @property {number} remainingDays
 * @property {string} purchaseDate
 */

/**
 * @typedef {Object} QrInfo
 * @property {string} token
 * @property {string} facility
 * @property {string} expireTime
 * @property {string} createdTime
 */

/**
 * @typedef {Object} PointAccount
 * @property {number} id
 * @property {number} balance
 * @property {string} lastUpdated
 * @property {string} createdTime
 */

/**
 * @typedef {Object} PointLog
 * @property {number} id
 * @property {string} type
 * @property {number} amount
 * @property {number} balanceBefore
 * @property {number} balanceAfter
 * @property {string} description
 * @property {string} idempotencyKey
 * @property {string} createdTime
 */

/**
 * @typedef {Object} EntryLog
 * @property {number} id
 * @property {string} facility
 * @property {string} facilityName
 * @property {string} entryTime
 * @property {string|null} exitTime
 * @property {number|null} durationMinutes
 * @property {number|null} pointsEarned
 * @property {string} ticketTitle
 * @property {string} status
 */

/**
 * @typedef {Object} RewardRate
 * @property {number} id
 * @property {string} facility
 * @property {string} title
 * @property {number} pointsPerMinute
 * @property {number} purchaseRewardRate
 * @property {string} createdTime
 */

export default {}

