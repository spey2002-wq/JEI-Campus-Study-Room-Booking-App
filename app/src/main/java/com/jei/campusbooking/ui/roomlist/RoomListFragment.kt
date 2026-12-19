package com.jei.campusbooking.ui.roomlist

import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.MenuProvider
import androidx.core.view.isVisible
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.jei.campusbooking.MainActivity
import com.jei.campusbooking.R
import com.jei.campusbooking.data.SessionManager
import com.jei.campusbooking.databinding.FragmentRoomListBinding
import kotlinx.coroutines.launch

class RoomListFragment : Fragment() {
    private var _binding: FragmentRoomListBinding? = null
    private val binding get() = _binding!!
    private val viewModel: RoomListViewModel by viewModels()
    private val adapter = RoomAdapter { room ->
        findNavController().navigate(
            RoomListFragmentDirections.actionRoomListToDetail(room.roomId)
        )
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRoomListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        requireActivity().addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.menu_session, menu)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                if (menuItem.itemId != R.id.action_logout) return false
                SessionManager(requireContext()).clear()
                (requireActivity() as MainActivity).restartAtLogin()
                return true
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)

        binding.roomList.adapter = adapter
        binding.searchInput.doOnTextChanged { text, _, _, _ ->
            viewModel.setQuery(text?.toString().orEmpty())
        }
        binding.capacityChips.setOnCheckedStateChangeListener { _, checkedIds ->
            val capacity = when (checkedIds.firstOrNull()) {
                R.id.chip_2 -> 2
                R.id.chip_4 -> 4
                R.id.chip_8 -> 8
                else -> 0
            }
            viewModel.setMinCapacity(capacity)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.currentUser.collect { user ->
                        if (user == null) {
                            binding.greeting.text = getString(R.string.greeting_guest)
                            binding.roleLine.text = ""
                        } else {
                            binding.greeting.text = getString(R.string.greeting_name, user.fullName)
                            binding.roleLine.text = getString(R.string.role_line, user.department, user.role)
                        }
                    }
                }
                launch {
                    viewModel.rooms.collect { rooms ->
                        adapter.submitList(rooms)
                        binding.emptyText.isVisible = rooms.isEmpty()
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
