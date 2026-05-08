export class Storage {
  static get(key) {
    try {
      const value = localStorage.getItem(key);
      return value ? JSON.parse(value) : null;
    } catch {
      return null;
    }
  }

  static set(key, value) {
    try {
      localStorage.setItem(key, JSON.stringify(value));
      return true;
    } catch {
      return false;
    }
  }

  static remove(key) {
    try {
      localStorage.removeItem(key);
      return true;
    } catch {
      return false;
    }
  }

  static clear() {
    try {
      localStorage.clear();
      return true;
    } catch {
      return false;
    }
  }

  static getTheme() {
    return this.get('blog_theme') || 'light';
  }

  static setTheme(theme) {
    return this.set('blog_theme', theme);
  }

  static getReadPosts() {
    return this.get('read_posts') || [];
  }

  static addReadPost(postId) {
    const readPosts = this.getReadPosts();
    if (!readPosts.includes(postId)) {
      readPosts.push(postId);
      return this.set('read_posts', readPosts);
    }
    return true;
  }

  static isPostRead(postId) {
    const readPosts = this.getReadPosts();
    return readPosts.includes(postId);
  }

  static getReadingProgress(postId) {
    const progress = this.get('reading_progress');
    return progress ? progress[postId] || 0 : 0;
  }

  static setReadingProgress(postId, progress) {
    const existing = this.get('reading_progress') || {};
    existing[postId] = progress;
    return this.set('reading_progress', existing);
  }
}