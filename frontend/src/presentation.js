export function statusText(status) {
  if (status === 'PENDING_REVIEW') return '待审核'
  if (status === 'PENDING_REPAIR') return '待派工'
  if (status === 'IN_PROGRESS') return '维修中'
  if (status === 'COMPLETED') return '已完成'
  if (status === 'REVIEWED') return '已评价'
  if (status === 'REJECTED') return '已驳回'
  return status || '--'
}

export function actionText(action) {
  if (action === 'CREATE') return '提交报修'
  if (action === 'AUDIT_PASS') return '审核通过'
  if (action === 'AUDIT_REJECT') return '审核驳回'
  if (action === 'ASSIGN') return '派工'
  if (action === 'TAKE_ORDER') return '接单'
  if (action === 'COMPLETE') return '完工'
  if (action === 'REVIEW') return '评价'
  return action || '--'
}

export function dormTextById(dormId, dormMap) {
  const dorm = dormMap[dormId]
  if (!dorm) return `宿舍${dormId}`
  return `${dorm.building}${dorm.room}室`
}
