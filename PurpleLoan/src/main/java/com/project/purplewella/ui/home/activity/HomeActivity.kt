package com.project.purplewella.ui.home.activity

import android.view.ViewGroup
import androidx.core.view.forEach
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.didi.drouter.annotation.Router
import com.project.lib.base.ui.mvvm.BaseMvvmActivity
import com.project.purplewella.BR
import com.project.purplewella.R
import com.project.purplewella.app.AppRouter
import com.project.purplewella.app.isLogin
import com.project.purplewella.app.toast
import com.project.purplewella.databinding.AcHomeBinding
import com.project.purplewella.event.AuthEvent
import com.project.purplewella.ui.home.fg.BillFragment
import com.project.purplewella.ui.home.fg.LoanFragment
import com.project.purplewella.ui.home.fg.MeFragment
import com.project.purplewella.ui.home.vm.HomeVM
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

@Router(path = "/home")
class HomeActivity : BaseMvvmActivity<AcHomeBinding, HomeVM>() {

    var backMark: Long = 0L

    override fun getLayoutId(): Int = R.layout.ac_home

    override fun getVariableId(): Int = BR.model

    override fun getViewModelClass(): Class<HomeVM> = HomeVM::class.java

    override fun onBindingReady() {
        super.onBindingReady()
        binding.viewPager.apply {
            isUserInputEnabled = false
            offscreenPageLimit = 4
        }.adapter = HomeFragmentAdapter(this)

        binding.tabLoan.setOnClickListener {
            if (binding.viewPager.currentItem == 0) return@setOnClickListener
            setCurrentItem(0)
        }

        binding.tabBill.setOnClickListener {
            if (!checkLogin() || binding.viewPager.currentItem == 1) return@setOnClickListener
            setCurrentItem(1)
        }
        binding.tabMe.setOnClickListener {
            if (!checkLogin() || binding.viewPager.currentItem == 2) return@setOnClickListener
            setCurrentItem(2)
        }

        setCurrentItem(0)
    }

    override fun onViewModelReady() {
        binding.viewPager.adapter = HomeFragmentAdapter(this)
        viewModel.pendingPos.observe(this) { setCurrentItem(it) }
    }

    override fun isImmersionBarEnabled(): Boolean = true

    private fun setCurrentItem(pos: Int) {
        binding.tabLoan.selectedAll(pos == 0)
        binding.tabBill.selectedAll(pos == 1)
        binding.tabMe.selectedAll(pos == 2)
        binding.viewPager.setCurrentItem(pos, false)
    }

    private fun ViewGroup.selectedAll(selected: Boolean) {
        isSelected = selected
        forEach {
            it.isSelected = selected
            if (it is ViewGroup) it.selectedAll(selected)
        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        System.currentTimeMillis().apply {
            if (this - backMark > 1000L) {
                backMark = this
                toast(getString(R.string.exit_tips), outsideTouchable = true)
            } else {
                moveTaskToBack(false)
            }
        }

    }

    private fun checkLogin(): Boolean {
        return if (!isLogin()) {
            AppRouter.auth(this)
            false
        } else true
    }

    override fun isRegisterEventBus(): Boolean = true

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onAuthChanged(event: AuthEvent) {
        if (!event.isLogin) setCurrentItem(0)
    }
}

class HomeFragmentAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> LoanFragment()
            1 -> BillFragment()
            2-> MeFragment()
            else -> MeFragment()
        }
    }

    override fun getItemCount(): Int = 4
}