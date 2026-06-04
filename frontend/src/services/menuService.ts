import api from './api'

export const menuService = {
  getCategories(activeOnly?: boolean) {
    return api.get('/menu/categories', { params: { activeOnly } })
  },
  getItems(categoryId?: number, availableOnly?: boolean) {
    return api.get('/menu/items', { params: { categoryId, availableOnly } })
  }
}
