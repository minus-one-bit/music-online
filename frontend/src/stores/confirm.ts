import { defineStore } from 'pinia'

export interface ConfirmOptions {
  title?: string
  message: string
  confirmText?: string
  cancelText?: string
  danger?: boolean
}

let pendingResolve: ((value: boolean) => void) | null = null

export const useConfirmStore = defineStore('confirm', {
  state: () => ({
    open: false,
    options: {
      title: '确认操作',
      message: '',
      confirmText: '确认',
      cancelText: '取消',
      danger: false
    } as ConfirmOptions
  }),
  actions: {
    ask(options: ConfirmOptions | string): Promise<boolean> {
      const normalized = typeof options === 'string' ? { message: options } : options
      if (pendingResolve) {
        pendingResolve(false)
      }
      this.options = {
        title: normalized.title || '确认操作',
        message: normalized.message,
        confirmText: normalized.confirmText || '确认',
        cancelText: normalized.cancelText || '取消',
        danger: Boolean(normalized.danger)
      }
      this.open = true
      return new Promise<boolean>((resolve) => {
        pendingResolve = resolve
      })
    },
    respond(value: boolean) {
      this.open = false
      const resolve = pendingResolve
      pendingResolve = null
      resolve?.(value)
    }
  }
})

export function confirmAction(options: ConfirmOptions | string): Promise<boolean> {
  return useConfirmStore().ask(options)
}
