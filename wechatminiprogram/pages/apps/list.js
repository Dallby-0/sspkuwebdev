const { getApps } = require('../../data/getApps')
const { getUseMock, setUseMock } = require('../../utils/env')

Page({
  data: {
    useMock: getUseMock(),
    list: [],
    loading: false,
    error: '',
    skeleton: new Array(6).fill(0),
    // 排序相关数据
    sortBy: 'default',
    sortIndex: 0,
    sortOptions: [
      { label: '默认排序', value: 'default' },
      { label: '按评分', value: 'rating' },
      { label: '按下载量', value: 'downloads' }
    ],
    // 新增：排序显示文本
    sortDisplayText: '选择排序方式'
    
  },

  onSortChange(e) {
    const sortIndex = parseInt(e.detail.value)
    const sortBy = this.data.sortOptions[sortIndex].value
    const sortDisplayText = this.data.sortOptions[sortIndex].label
    
    this.setData({ 
      sortBy,
      sortIndex,
      sortDisplayText
    })
    this.applySort()
  },

  onLoad() { this.loadData() },

  onPullDownRefresh() {
    this.loadData().finally(() => wx.stopPullDownRefresh())
  },

  onToggleMock(e) {
    const v = !!e.detail.value
    setUseMock(v)
    this.setData({ useMock: v })
    this.loadData()
  },

  async loadData() {
    this.setData({ loading: true, error: '' })
    try {
      const list = await getApps()
      this.setData({ list })
    } catch (e) {
      this.setData({ error: e.message || '加载失败' })
    } finally {
      this.setData({ loading: false })
    }
  },

  applySort() {
    const { list, sortBy } = this.data
    
    if (!list.length) return

    let sortedList = [...list]
    
    switch (sortBy) {
      case 'rating':
        // 按评分降序（评分高的在前）
        sortedList.sort((a, b) => (b.rating || 0) - (a.rating || 0))
        break
      case 'downloads':
        // 按下载量降序（下载量多的在前）
        sortedList.sort((a, b) => (b.downloads || 0) - (a.downloads || 0))
        break
      case 'default':
      default:
        // 默认排序，按ID升序
        sortedList.sort((a, b) => (a.id || 0) - (b.id || 0))
        break
    }
    
    this.setData({ list: sortedList })
  },
})
